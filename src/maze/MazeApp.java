package maze;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public final class MazeApp extends JPanel {
    static final Maze DEMO = new Maze("S..#...", ".#.#.#.", "...#.#.", ".#...#E", ".......");

    // ---- Minecraft-style look ----
    private static final Color CREAM = new Color(252, 246, 228);
    private static final Color WOOD_LIGHT = new Color(240, 222, 170);
    private static final Color WOOD_DARK = new Color(122, 84, 40);
    private static final Color GRASS = new Color(104, 172, 52);
    private static final Color DIRT = new Color(134, 96, 67);
    private static final Color SAND = new Color(241, 227, 178);
    private static final Font PIXEL = new Font(Font.MONOSPACED, Font.BOLD, 14);

    private static final String[] STEVE = {
        "HHHHHHHH",
        "HHHHHHHH",
        "HSSSSSSH",
        "SBWSSWBS",
        "SSSMMSSS",
        "SCCCCCCS",
        "SCCCCCCS",
        "SCCCCCCS",
        ".PPPPPP.",
        ".PP..PP.",
        ".PP..PP.",
        ".GG..GG."
    };
    private static final Map<Character, Color> STEVE_PAL = Map.of(
        'H', new Color(74, 46, 24), 'S', new Color(198, 134, 100), 'W', Color.WHITE,
        'B', new Color(60, 60, 200), 'M', new Color(120, 60, 50), 'C', new Color(0, 170, 170),
        'P', new Color(70, 50, 160), 'G', new Color(110, 110, 110));

    private static final String[] HOUSE = {
        "....RR....",
        "..RRRRRR..",
        ".RRRRRRRR.",
        "RRRRRRRRRR",
        ".WWWWWWWW.",
        ".WLWDDWLW.",
        ".WWWDDWWW.",
        ".SSSDDSSS."
    };
    private static final Map<Character, Color> HOUSE_PAL = Map.of(
        'R', new Color(130, 80, 40), 'W', new Color(165, 125, 70), 'L', new Color(150, 200, 230),
        'D', new Color(85, 55, 30), 'S', new Color(125, 125, 125));

    private static final String[] FIRE = {
        "....R...",
        "...RO..R",
        "..ROO.RO",
        ".RROORRO",
        ".ROYYOOR",
        "RROYYYOR",
        "ROOYYYOR",
        ".ROOOOR."
    };
    private static final String[] FIRE_FLIP = flip(FIRE);
    private static final Map<Character, Color> FIRE_PAL = Map.of(
        'R', new Color(210, 50, 20), 'O', new Color(255, 140, 20), 'Y', new Color(255, 225, 70));
    // Steve after touching fire: charred black.
    private static final Map<Character, Color> BURNT_PAL = Map.of(
        'H', new Color(15, 15, 15), 'S', new Color(55, 42, 36), 'W', new Color(200, 200, 200),
        'B', new Color(25, 25, 25), 'M', new Color(25, 18, 15), 'C', new Color(38, 38, 38),
        'P', new Color(28, 26, 34), 'G', new Color(18, 18, 18));

    private static final String[] FLOWER = {
        ".PPP.",
        "PPYPP",
        ".PPP.",
        "..G..",
        ".GG..",
        "..G.."
    };
    private static final Color STEM = new Color(46, 120, 30);
    @SuppressWarnings("unchecked")
    private static final Map<Character, Color>[] FLOWER_PALS = new Map[] {
        Map.of('P', new Color(220, 40, 40), 'Y', new Color(255, 220, 60), 'G', STEM),      // red poppy
        Map.of('P', new Color(255, 215, 40), 'Y', new Color(230, 130, 20), 'G', STEM),     // dandelion
        Map.of('P', new Color(70, 110, 230), 'Y', new Color(255, 255, 255), 'G', STEM)     // blue orchid
    };

    private GameState game;
    private final Board board = new Board();
    private final JLabel message = new JLabel(" ", SwingConstants.CENTER);
    private final SoundFx sound = new SoundFx();
    private final Random random = new Random();

    private List<Cell> hint = null;             // seluruh jalur terpendek yang ditampilkan, null = tidak ada
    private int level = 0;                      // 0-based; level yang tampil = level + 1
    private int unlockedMax = 5;                // level 1..5 terbuka di awal
    private final JComboBox<Integer> levelBox = new JComboBox<>();
    private boolean updatingBox;                // mencegah listener aktif saat isi dropdown diubah

    private final List<Cell> trail = new ArrayList<>();   // jalan yang dilalui pemain
    private List<Cell> bestPath = List.of();              // jalur terpendek (BFS) setelah menang
    private boolean showCompare;
    private int stars;

    private boolean pulse;
    private Timer burnTimer;
    private boolean burning;
    private int burns;
    private Set<Cell> hazards = new HashSet<>();
    private final Set<Cell> tntCells = new HashSet<>();

    public MazeApp(GameState game) {
        super(new BorderLayout(8, 8));
        this.game = game;
        setBackground(CREAM);
        setBorder(new EmptyBorder(12, 12, 12, 12));

        message.setFont(PIXEL);
        message.setForeground(new Color(60, 40, 20));

        // Baris 1: gerak + hint + restart + new maze + sound
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        bar.setOpaque(false);
        direction(bar, "Up", "UP", "W", -1, 0);
        direction(bar, "Down", "DOWN", "S", 1, 0);
        direction(bar, "Left", "LEFT", "A", 0, -1);
        direction(bar, "Right", "RIGHT", "D", 0, 1);

        JButton ask = button("Hint");
        ask.addActionListener(e -> showHint());
        bar.add(ask);
        JButton reset = button("Restart");
        reset.addActionListener(e -> {
            cancelBurn();
            game().reset();
            resetRun();
            hint = null;
            sound.play("click");
            draw("Restarted.");
        });
        bar.add(reset);
        JButton fresh = button("New Maze");
        fresh.addActionListener(e -> loadLevel(level + 1));   // acak ulang level yang sedang dimainkan
        bar.add(fresh);
        JButton mute = button("Sound: ON");
        mute.addActionListener(e -> {
            boolean on = sound.toggle();
            mute.setText(on ? "Sound: ON" : "Sound: OFF");
            sound.play("click");
        });
        bar.add(mute);

        // Baris 2: compare + next level + pilih level
        JPanel bar2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        bar2.setOpaque(false);
        JButton compare = button("Compare");
        compare.addActionListener(e -> {
            if (!game.won()) { draw("Finish the maze first."); return; }
            showCompare = !showCompare;
            sound.play("click");
            draw(showCompare ? "Green = shortest (BFS), Orange = your path." : resultText());
        });
        bar2.add(compare);
        JButton next = button("Next Level");
        next.addActionListener(e -> {
            if (game.won()) loadLevel(level + 2); else draw("Finish the maze first.");
        });
        bar2.add(next);
        JLabel lv = new JLabel("Level:");
        lv.setFont(PIXEL);
        bar2.add(lv);
        levelBox.setFont(PIXEL);
        levelBox.setFocusable(false);   // supaya tombol panah/WASD tetap berfungsi
        levelBox.addActionListener(e -> {
            if (updatingBox || levelBox.getSelectedItem() == null) return;
            loadLevel((Integer) levelBox.getSelectedItem());
        });
        bar2.add(levelBox);

        JPanel controls = new JPanel(new GridLayout(2, 1, 0, 6));
        controls.setOpaque(false);
        controls.add(bar);
        controls.add(bar2);

        JPanel south = new JPanel(new BorderLayout(0, 6));
        south.setOpaque(false);
        south.add(controls, BorderLayout.NORTH);
        south.add(message, BorderLayout.SOUTH);

        add(new Banner(), BorderLayout.NORTH);
        add(board, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        new Timer(450, e -> { pulse = !pulse; if (hint != null || burning || !hazards.isEmpty()) board.repaint(); }).start();
        refreshLevelBox();
        resetRun();
        draw("Guide Steve home. Arrows / WASD / buttons.");
    }

    private GameState game() { return game; }

    private JButton button(String text) {
        JButton b = new JButton(text);
        b.setFont(PIXEL);
        b.setFocusPainted(false);
        b.setFocusable(false);
        b.setOpaque(true);
        b.setBackground(new Color(110, 170, 60));
        b.setForeground(Color.WHITE);
        b.setBorder(BorderFactory.createCompoundBorder(new LineBorder(WOOD_DARK, 2),
                new EmptyBorder(4, 10, 4, 10)));
        return b;
    }

    private void direction(JPanel bar, String label, String key, String altKey, int dr, int dc) {
        Action action = new AbstractAction(label) {
            public void actionPerformed(ActionEvent event) {
                if (burning) return;
                if (game.won()) { draw(resultText()); return; }
                boolean moved = game.move(dr, dc);
                if (moved) {
                    updateHint();
                    trail.add(game.player());
                }
                if (moved && hazards.contains(game.player())) { burn(); return; }
                if (game.won()) {
                    finishLevel();
                } else if (moved) {
                    sound.play("step");
                    draw("Keep exploring.");
                } else {
                    sound.play("bump");
                    draw("Blocked!");
                }
            }
        };
        JButton b = button(label);
        b.setAction(action);
        b.setFont(PIXEL);
        bar.add(b);
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), key);
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(altKey), key);
        getActionMap().put(key, action);
    }

    // ---- hint: seluruh jalur terpendek ----
    private void showHint() {
        if (burning) return;
        if (game.won()) { draw("Already at the house."); return; }
        try {
            List<Cell> route = game.route();
            if (route.size() > 1) {
                hint = new ArrayList<>(route.subList(1, route.size()));   // buang posisi Steve sendiri
                sound.play("hint");
                draw("Follow the glowing orbs! (" + hint.size() + " steps)");
            } else {
                hint = null;
                sound.play("bump");
                draw("No route to the house.");
            }
        } catch (UnsupportedOperationException unfinished) {
            draw(unfinished.getMessage());
        }
    }

    /** Jika Steve masih di jalur hint, buang sel yang sudah dilewati; jika menyimpang, hapus hint. */
    private void updateHint() {
        if (hint == null) return;
        int i = hint.indexOf(game.player());
        if (i >= 0) {
            hint = new ArrayList<>(hint.subList(i + 1, hint.size()));
            if (hint.isEmpty()) hint = null;
        } else {
            hint = null;
        }
    }

    // ---- run tracking, bintang, perbandingan ----
    private void resetRun() {
        trail.clear();
        trail.add(game.player());
        showCompare = false;
    }

    private void finishLevel() {
        bestPath = new BfsFinder().path(game.maze(), game.maze().start(), game.maze().exit());
        stars = calcStars(game.moves(), bestPath.size() - 1);
        sound.play("win");
        draw(resultText());
    }

    private String resultText() {
        return "Home! " + game.moves() + " moves (best " + (bestPath.size() - 1) + ") - "
                + stars + "/5 stars. Press Compare.";
    }

    /** 5 bintang jika langkah == optimal; makin boros makin sedikit. */
    private static int calcStars(int moves, int optimal) {
        if (moves <= optimal) return 5;
        if (moves * 4 <= optimal * 5) return 4;   // <= 1,25x
        if (moves * 2 <= optimal * 3) return 3;   // <= 1,5x
        if (moves <= optimal * 2) return 2;
        return 1;
    }

    private static void star(Graphics2D g, double cx, double cy, double r, boolean filled) {
        Path2D.Double p = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double ang = -Math.PI / 2 + i * Math.PI / 5;
            double rad = (i % 2 == 0) ? r : r * 0.45;
            double x = cx + rad * Math.cos(ang), y = cy + rad * Math.sin(ang);
            if (i == 0) p.moveTo(x, y); else p.lineTo(x, y);
        }
        p.closePath();
        g.setColor(filled ? new Color(255, 215, 40) : new Color(90, 90, 90));
        g.fill(p);
        g.setColor(new Color(120, 80, 10));
        g.draw(p);
    }

    // ---- pilih / muat level ----
    /** Memuat level n (mulai dari 1). Level 1 = maze DEMO, level 2+ = maze acak yang makin besar. */
    private void loadLevel(int n) {
        cancelBurn();
        level = n - 1;
        if (n == 1) {
            game = new GameState(DEMO, new BfsFinder());
            hazards = new HashSet<>();
            tntCells.clear();
        } else {
            int h = Math.min(7 + 2 * ((n - 2) / 2), 13);
            int w = Math.min(9 + 2 * ((n - 2) / 2), 17);
            String[] previous = rows(game.maze());
            String[] rows;
            do {
                rows = MazeGenerator.generate(h, w, random);
            } while (java.util.Arrays.equals(rows, previous));
            game = new GameState(new Maze(rows), new BfsFinder());
            hazards = placeHazards(game.maze(), Math.min(2 + level, 8));
        }
        resetRun();
        hint = null;
        burns = 0;

        // Sampai di level terakhir yang terbuka -> buka 5 level lagi.
        while (n >= unlockedMax) unlockedMax += 5;
        refreshLevelBox();

        sound.play("level");
        board.revalidate();
        draw(n == 1 ? "Guide Steve home." : "Level " + n + "! Beware of fire and TNT.");
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) window.pack();
    }

    private void refreshLevelBox() {
        updatingBox = true;
        levelBox.removeAllItems();
        for (int i = 1; i <= unlockedMax; i++) levelBox.addItem(i);
        levelBox.setSelectedItem(level + 1);
        updatingBox = false;
    }

    private static String[] rows(Maze m) {
        String[] out = new String[m.height()];
        for (int r = 0; r < m.height(); r++) {
            StringBuilder sb = new StringBuilder();
            for (int c = 0; c < m.width(); c++) sb.append(m.open(new Cell(r, c)) ? '.' : '#');
            out[r] = sb.toString();
        }
        return out;
    }

    private void draw(String feedback) {
        message.setText("Level " + (level + 1) + "   |   Moves " + game.moves()
                + (hazards.isEmpty() ? "" : "   |   Burns " + burns) + "   |   " + feedback);
        board.repaint();
    }

    // ---- hazards: fire and TNT ----
    private boolean isTnt(Cell c) { return tntCells.contains(c); }

    private void burn() {
        burning = true;
        burns++;
        hint = null;
        boolean tnt = isTnt(game.player());
        sound.play(tnt ? "explosion" : "burn");
        draw(tnt ? "BOOM! Steve got blasted!" : "Ouch! Steve is toast!");
        burnTimer = new Timer(1500, e -> {
            burning = false;
            game.reset();
            resetRun();
            hint = null;
            sound.play("click");
            draw("Back to start. Avoid fire and TNT!");
        });
        burnTimer.setRepeats(false);
        burnTimer.start();
    }

    private void cancelBurn() {
        if (burnTimer != null) { burnTimer.stop(); burnTimer = null; }
        burning = false;
    }

    /**
     * Hazards go only on dead-end cells of the "distance to exit" map: cells with no neighbour
     * farther from the exit. A shortest route never passes through such a cell, so plain BFS and
     * the Hint stay correct without knowing about hazards, and the exit is always reachable.
     */
    private Set<Cell> placeHazards(Maze m, int want) {
        Map<Cell, Integer> dist = new java.util.HashMap<>();
        ArrayDeque<Cell> queue = new ArrayDeque<>();
        dist.put(m.exit(), 0);
        queue.add(m.exit());
        while (!queue.isEmpty()) {
            Cell cur = queue.poll();
            for (Cell n : m.neighbours(cur)) {
                if (!dist.containsKey(n)) { dist.put(n, dist.get(cur) + 1); queue.add(n); }
            }
        }
        List<Cell> candidates = new ArrayList<>();
        for (Cell p : dist.keySet()) {
            if (p.equals(m.start()) || p.equals(m.exit())) continue;
            boolean onSomeRoute = false;
            for (Cell n : m.neighbours(p)) {
                if (dist.get(n) > dist.get(p)) { onSomeRoute = true; break; }
            }
            if (!onSomeRoute) candidates.add(p);
        }
        Collections.shuffle(candidates, random);
        List<Cell> chosen = candidates.subList(0, Math.min(want, candidates.size()));
        tntCells.clear();
        for (int i = 0; i < chosen.size(); i++) {
            if (i % 2 == 1) tntCells.add(chosen.get(i));   // alternate fire / TNT
        }
        return new HashSet<>(chosen);
    }

    private static String[] flip(String[] rows) {
        String[] out = new String[rows.length];
        for (int i = 0; i < rows.length; i++) out[i] = new StringBuilder(rows[i]).reverse().toString();
        return out;
    }

    // ---- painting helpers ----
    private static int noise(int r, int c, int i, int j) {
        int h = r * 73856093 ^ c * 19349663 ^ i * 83492791 ^ j * 374761393;
        h ^= h >>> 13;
        h *= 1274126177;
        return (h >>> 11) & 7;
    }

    private static Color shade(Color base, int k, int amount) {
        int d = (k - 3) * amount;
        return new Color(Math.max(0, Math.min(255, base.getRed() + d)),
                Math.max(0, Math.min(255, base.getGreen() + d)),
                Math.max(0, Math.min(255, base.getBlue() + d)));
    }

    /** Draws a pixel-art sprite; unit may be fractional so it scales with the tile size. */
    private static void sprite(Graphics2D g, String[] rows, Map<Character, Color> pal,
                               double x, double y, double unit) {
        for (int j = 0; j < rows.length; j++) {
            for (int i = 0; i < rows[j].length(); i++) {
                Color col = pal.get(rows[j].charAt(i));
                if (col == null) continue;
                int x0 = (int) Math.round(x + i * unit), x1 = (int) Math.round(x + (i + 1) * unit);
                int y0 = (int) Math.round(y + j * unit), y1 = (int) Math.round(y + (j + 1) * unit);
                g.setColor(col);
                g.fillRect(x0, y0, Math.max(1, x1 - x0), Math.max(1, y1 - y0));
            }
        }
    }

    private final class Board extends JComponent {
        private int T = 48;   // current tile size in pixels, recomputed on every paint

        Board() { setOpaque(false); }

        /** Largest tile (16..64 px) that lets the whole maze fit into w x h. */
        private int fit(int w, int h, Maze m) {
            return Math.max(16, Math.min(64, Math.min((w - 24) / m.width(), (h - 24) / m.height())));
        }

        @Override public Dimension getPreferredSize() {
            Maze m = game.maze();
            Rectangle screen;
            try {
                screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            } catch (HeadlessException e) {
                screen = new Rectangle(0, 0, 1280, 800);
            }
            // Leave room for the title bar, banner, two button rows and the message line.
            int t = Math.min(48, fit(screen.width - 60, screen.height - 310, m));
            return new Dimension(m.width() * t + 24, m.height() * t + 24);
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Maze m = game.maze();
            T = fit(getWidth(), getHeight(), m);
            double k = T / 48.0;
            int w = m.width() * T, h = m.height() * T;
            int ox = (getWidth() - w) / 2, oy = (getHeight() - h) / 2;

            int b = Math.max(3, T / 8);
            g.setColor(WOOD_DARK);
            g.fillRect(ox - b, oy - b, w + 2 * b, h + 2 * b);

            for (int r = 0; r < m.height(); r++) {
                for (int c = 0; c < m.width(); c++) {
                    Cell p = new Cell(r, c);
                    int x = ox + c * T, y = oy + r * T;
                    if (m.open(p)) sand(g, m, x, y, r, c); else wall(g, m, x, y, r, c);
                }
            }

            // Hazards: fire and TNT.
            for (Cell hz : hazards) {
                int x = ox + hz.col() * T, y = oy + hz.row() * T;
                if (isTnt(hz)) {
                    if (!(burning && hz.equals(game.player()))) tnt(g, x, y);
                } else {
                    sprite(g, pulse ? FIRE_FLIP : FIRE, FIRE_PAL, x, y, T / 8.0);
                }
            }

            // Steve's house at the exit.
            Cell ex = m.exit();
            double hu = T * 0.8 / 10;
            sprite(g, HOUSE, HOUSE_PAL, ox + ex.col() * T + (T - 10 * hu) / 2,
                    oy + ex.row() * T + (T - 8 * hu) / 2, hu);

            // Red arrow on the entrance while Steve is elsewhere.
            Cell st = m.start();
            if (!st.equals(game.player())) {
                int x = ox + st.col() * T, y = oy + st.row() * T;
                g.setColor(new Color(210, 50, 40));
                g.fillPolygon(new int[]{x + (int) (12 * k), x + (int) (12 * k), x + (int) (36 * k)},
                        new int[]{y + (int) (12 * k), y + (int) (36 * k), y + (int) (24 * k)}, 3);
            }

            // Hint: seluruh jalur terpendek sebagai deretan XP orb.
            if (hint != null) {
                for (int idx = 0; idx < hint.size(); idx++) {
                    Cell hc = hint.get(idx);
                    int cx = ox + hc.col() * T + T / 2, cy = oy + hc.row() * T + T / 2;
                    boolean next = (idx == 0);                 // orb pertama dibuat lebih besar
                    double scale = next ? 1.0 : 0.6;
                    double d = (pulse ? 20 : 16) * k * scale;
                    g.setColor(new Color(190, 255, 60, next ? 90 : 60));
                    g.fill(new Ellipse2D.Double(cx - d, cy - d, 2 * d, 2 * d));
                    g.setColor(new Color(150, 220, 30));
                    g.fill(new Ellipse2D.Double(cx - 9 * k * scale, cy - 9 * k * scale, 18 * k * scale, 18 * k * scale));
                    g.setColor(new Color(235, 255, 140));
                    g.fill(new Ellipse2D.Double(cx - 5 * k * scale, cy - 6 * k * scale, 7 * k * scale, 7 * k * scale));
                }
            }

            // Perbandingan jalur: hijau tebal = BFS, oranye tipis = jalan pemain.
            if (showCompare && game.won()) {
                drawRoute(g, bestPath, ox, oy, new Color(60, 200, 60, 150), T / 3f);
                drawRoute(g, trail, ox, oy, new Color(230, 90, 20, 230), T / 8f);
            }

            // Steve.
            Cell pl = game.player();
            int px = ox + pl.col() * T, py = oy + pl.row() * T;
            g.setColor(new Color(0, 0, 0, 55));
            g.fill(new Ellipse2D.Double(px + 8 * k, py + T - 9 * k, T - 16 * k, 7 * k));
            if (burning && isTnt(pl)) {
                g.setColor(new Color(255, 150, 30, 170));
                g.fillOval(px - (int) (14 * k), py - (int) (14 * k), T + (int) (28 * k), T + (int) (28 * k));
                g.setColor(new Color(255, 230, 90, 220));
                g.fillOval(px - (int) (4 * k), py - (int) (4 * k), T + (int) (8 * k), T + (int) (8 * k));
            }
            double su = T / 12.0;
            sprite(g, STEVE, burning ? BURNT_PAL : STEVE_PAL, px + (T - 8 * su) / 2, py + T - 12 * su - k, su);
            if (burning) {
                if (!isTnt(pl)) {
                    sprite(g, pulse ? FIRE_FLIP : FIRE, FIRE_PAL, px + T / 4.0, py + T * 5 / 12.0, T / 16.0);
                    sprite(g, pulse ? FIRE : FIRE_FLIP, FIRE_PAL, px - k, py + 30 * k, T / 24.0);
                    sprite(g, pulse ? FIRE : FIRE_FLIP, FIRE_PAL, px + T - 15 * k, py + 28 * k, T / 24.0);
                }
                g.setColor(new Color(90, 90, 90, 130));
                for (int i = 0; i < 3; i++) {
                    g.fillOval((int) (px + (10 + i * 7 + (pulse ? 3 : 0)) * k), (int) (py - (8 + i * 10) * k),
                            (int) (12 * k), (int) (12 * k));
                }
            }

            // Overlay kemenangan + bintang (disembunyikan saat mode Compare).
            if (game.won() && !showCompare) {
                g.setColor(new Color(20, 40, 10, 170));
                g.fillRect(ox, oy + h / 2 - 55, w, 110);
                g.setFont(new Font(Font.MONOSPACED, Font.BOLD, Math.max(14, Math.min(30, w / 14))));
                String t1 = "STEVE IS HOME!";
                FontMetrics fm = g.getFontMetrics();
                g.setColor(new Color(255, 230, 90));
                g.drawString(t1, ox + (w - fm.stringWidth(t1)) / 2, oy + h / 2 - 25);
                double r = Math.max(10, Math.min(18, w / 30.0));
                for (int i = 0; i < 5; i++) {
                    star(g, ox + w / 2.0 + (i - 2) * r * 2.6, oy + h / 2.0 + 5, r, i < stars);
                }
                g.setFont(PIXEL);
                fm = g.getFontMetrics();
                String t2 = game.moves() + " moves | best " + (bestPath.size() - 1);
                g.setColor(Color.WHITE);
                g.drawString(t2, ox + (w - fm.stringWidth(t2)) / 2, oy + h / 2 + 48);
            }
            g.dispose();
        }

        private void drawRoute(Graphics2D g, List<Cell> route, int ox, int oy, Color col, float width) {
            g.setColor(col);
            g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 1; i < route.size(); i++) {
                Cell a = route.get(i - 1), c = route.get(i);
                g.drawLine(ox + a.col() * T + T / 2, oy + a.row() * T + T / 2,
                           ox + c.col() * T + T / 2, oy + c.row() * T + T / 2);
            }
            g.setStroke(new BasicStroke(1));
        }

        /** One of the 8x8 "pixels" of a tile; rounded so tiles of any size have no gaps. */
        private void px(Graphics2D g, int x, int y, int i, int j, Color c) {
            int x0 = x + i * T / 8, x1 = x + (i + 1) * T / 8;
            int y0 = y + j * T / 8, y1 = y + (j + 1) * T / 8;
            g.setColor(c);
            g.fillRect(x0, y0, x1 - x0, y1 - y0);
        }

        private void tnt(Graphics2D g, int x, int y) {
            int mg = Math.max(2, T / 12);
            g.setColor(new Color(200, 45, 35));
            g.fillRect(x + mg, y + mg, T - 2 * mg, T - 2 * mg);
            g.setColor(new Color(130, 20, 15));
            g.drawRect(x + mg, y + mg, T - 2 * mg - 1, T - 2 * mg - 1);
            g.setColor(Color.WHITE);
            int band = Math.max(8, T / 3);
            g.fillRect(x + mg, y + T / 2 - band / 2, T - 2 * mg, band);
            g.setColor(Color.BLACK);
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, Math.max(8, T / 4)));
            FontMetrics fm = g.getFontMetrics();
            g.drawString("TNT", x + (T - fm.stringWidth("TNT")) / 2, y + T / 2 + fm.getAscent() / 2 - 1);
        }

        private void sand(Graphics2D g, Maze m, int x, int y, int r, int c) {
            for (int j = 0; j < 8; j++) {
                for (int i = 0; i < 8; i++) px(g, x, y, i, j, shade(SAND, noise(r, c, i, j), 3));
            }
            // Shadow under a wall above.
            if (r > 0 && !m.open(new Cell(r - 1, c))) {
                g.setColor(new Color(90, 60, 20, 70));
                g.fillRect(x, y, T, Math.max(2, T / 8));
            }
        }

        private void wall(Graphics2D g, Maze m, int x, int y, int r, int c) {
            boolean exposed = r + 1 >= m.height() || m.open(new Cell(r + 1, c));
            int grassRows = exposed ? 5 : 8;
            for (int j = 0; j < 8; j++) {
                for (int i = 0; i < 8; i++) {
                    Color col = j < grassRows ? shade(GRASS, noise(r, c, i, j), 6)
                            : shade(j == 7 ? DIRT.darker() : DIRT, noise(r, c, i, j), 5);
                    px(g, x, y, i, j, col);
                }
            }
            // Flowers growing on the grass (stable per cell, roughly one wall in three).
            if (noise(r, c, 6, 6) < 3) {
                double u = T / 16.0;
                double off = (noise(r, c, 1, 6) - 3) * T / 40.0;
                sprite(g, FLOWER, FLOWER_PALS[noise(r, c, 3, 5) % 3], x + (T - 5 * u) / 2 + off, y + T / 8.0, u);
            }
        }
    }

    private static final class Banner extends JComponent {
        Banner() { setPreferredSize(new Dimension(300, 70)); }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            int w = getWidth(), h = getHeight();
            // Grass block icon.
            g.setColor(DIRT);
            g.fillRect(6, 24, 34, 28);
            g.setColor(GRASS);
            g.fillRect(6, 14, 34, 14);
            g.setColor(WOOD_LIGHT);
            g.fillRect(52, 6, w - 58, h - 12);
            g.setColor(WOOD_DARK);
            g.setStroke(new BasicStroke(4));
            g.drawRect(52, 6, w - 58, h - 12);
            int cx = 52 + (w - 58) / 2;
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 28));
            FontMetrics fm = g.getFontMetrics();
            String title = "HELP STEVE";
            g.setColor(new Color(200, 170, 110));
            g.drawString(title, cx - fm.stringWidth(title) / 2 + 2, 38);
            g.setColor(new Color(60, 40, 20));
            g.drawString(title, cx - fm.stringWidth(title) / 2, 36);
            g.setFont(PIXEL);
            fm = g.getFontMetrics();
            String sub = "Find the way home.";
            g.setColor(new Color(40, 110, 40));
            g.drawString(sub, cx - fm.stringWidth(sub) / 2, 58);
            g.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Maze Escape | ES234317");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(new MazeApp(new GameState(DEMO, new BfsFinder())));
            frame.pack();
            frame.setLocationByPlatform(true);
            frame.setVisible(true);
        });
    }
}
