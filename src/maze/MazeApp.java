package maze;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.geom.Ellipse2D;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public final class MazeApp extends JPanel {
    static final Maze DEMO = new Maze("S..#...", ".#.#.#.", "...#.#.", ".#...#E", ".......");

    // ---- Minecraft-style look ----
    private static final int T = 48;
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

    private GameState game;
    private final Board board = new Board();
    private final JLabel message = new JLabel(" ", SwingConstants.CENTER);
    private final SoundFx sound = new SoundFx();
    private final Random random = new Random();
    private Cell hint;
    private int level = 0;
    private boolean pulse;
    private Timer nextMaze;

    public MazeApp(GameState game) {
        super(new BorderLayout(8, 8));
        this.game = game;
        setBackground(CREAM);
        setBorder(new EmptyBorder(12, 12, 12, 12));

        message.setFont(PIXEL);
        message.setForeground(new Color(60, 40, 20));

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
            cancelNext();
            game().reset();
            hint = null;
            sound.play("click");
            draw("Restarted.");
        });
        bar.add(reset);
        JButton fresh = button("New Maze");
        fresh.addActionListener(e -> { cancelNext(); newMaze(); });
        bar.add(fresh);
        JButton mute = button("Sound: ON");
        mute.addActionListener(e -> {
            boolean on = sound.toggle();
            mute.setText(on ? "Sound: ON" : "Sound: OFF");
            sound.play("click");
        });
        bar.add(mute);

        JPanel south = new JPanel(new BorderLayout(0, 6));
        south.setOpaque(false);
        south.add(bar, BorderLayout.NORTH);
        south.add(message, BorderLayout.SOUTH);

        add(new Banner(), BorderLayout.NORTH);
        add(board, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        new Timer(450, e -> { pulse = !pulse; if (hint != null) board.repaint(); }).start();
        draw("Guide Steve to his house. Use arrow keys / WASD or the buttons.");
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
                if (game.won()) { draw("Steve is home! Next maze is coming..."); return; }
                boolean moved = game.move(dr, dc);
                if (moved) hint = null;
                if (game.won()) {
                    sound.play("win");
                    draw("Home sweet home!");
                    scheduleNextMaze();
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

    private void showHint() {
        if (game.won()) { draw("Already at the house."); return; }
        try {
            List<Cell> route = game.route();
            hint = route.size() > 1 ? route.get(1) : null;
            sound.play(hint == null ? "bump" : "hint");
            draw(hint == null ? "No route to the house." : "Try the glowing orb.");
        } catch (UnsupportedOperationException unfinished) {
            draw(unfinished.getMessage());
        }
    }

    // ---- new maze after victory ----
    private void scheduleNextMaze() {
        cancelNext();
        nextMaze = new Timer(2500, e -> newMaze());
        nextMaze.setRepeats(false);
        nextMaze.start();
    }

    private void cancelNext() {
        if (nextMaze != null) { nextMaze.stop(); nextMaze = null; }
    }

    private void newMaze() {
        level++;
        int h = Math.min(7 + 2 * ((level - 1) / 2), 13);
        int w = Math.min(9 + 2 * ((level - 1) / 2), 17);
        String[] previous = rows(game.maze());
        String[] rows;
        do {
            rows = MazeGenerator.generate(h, w, random);
        } while (java.util.Arrays.equals(rows, previous));
        game = new GameState(new Maze(rows), new BfsFinder());
        hint = null;
        sound.play("level");
        board.revalidate();
        draw("New maze! The walls changed.");
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) window.pack();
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
        message.setText("Maze " + (level + 1) + "   |   Moves " + game.moves() + "   |   " + feedback);
        board.repaint();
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

    private static void sprite(Graphics2D g, String[] rows, Map<Character, Color> pal, int x, int y, int u) {
        for (int j = 0; j < rows.length; j++) {
            for (int i = 0; i < rows[j].length(); i++) {
                Color col = pal.get(rows[j].charAt(i));
                if (col == null) continue;
                g.setColor(col);
                g.fillRect(x + i * u, y + j * u, u, u);
            }
        }
    }

    private final class Board extends JComponent {
        Board() { setOpaque(false); }

        @Override public Dimension getPreferredSize() {
            Maze m = game.maze();
            return new Dimension(m.width() * T + 24, m.height() * T + 24);
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Maze m = game.maze();
            int w = m.width() * T, h = m.height() * T;
            int ox = (getWidth() - w) / 2, oy = (getHeight() - h) / 2;

            g.setColor(WOOD_DARK);
            g.fillRect(ox - 6, oy - 6, w + 12, h + 12);

            for (int r = 0; r < m.height(); r++) {
                for (int c = 0; c < m.width(); c++) {
                    Cell p = new Cell(r, c);
                    int x = ox + c * T, y = oy + r * T;
                    if (m.open(p)) sand(g, m, x, y, r, c); else wall(g, m, x, y, r, c);
                }
            }

            // Steve's house at the exit.
            Cell ex = m.exit();
            int u = T / 10;
            sprite(g, HOUSE, HOUSE_PAL, ox + ex.col() * T + (T - 10 * u) / 2,
                    oy + ex.row() * T + (T - 8 * u) / 2, u);

            // Red arrow on the entrance while Steve is elsewhere.
            Cell st = m.start();
            if (!st.equals(game.player())) {
                int x = ox + st.col() * T, y = oy + st.row() * T;
                g.setColor(new Color(210, 50, 40));
                g.fillPolygon(new int[]{x + 12, x + 12, x + 36}, new int[]{y + 12, y + 36, y + 24}, 3);
            }

            // Hint: glowing XP orb.
            if (hint != null) {
                int cx = ox + hint.col() * T + T / 2, cy = oy + hint.row() * T + T / 2;
                int d = pulse ? 20 : 16;
                g.setColor(new Color(190, 255, 60, 90));
                g.fill(new Ellipse2D.Double(cx - d, cy - d, 2 * d, 2 * d));
                g.setColor(new Color(150, 220, 30));
                g.fill(new Ellipse2D.Double(cx - 9, cy - 9, 18, 18));
                g.setColor(new Color(235, 255, 140));
                g.fill(new Ellipse2D.Double(cx - 5, cy - 6, 7, 7));
            }

            // Steve.
            Cell pl = game.player();
            int px = ox + pl.col() * T, py = oy + pl.row() * T;
            g.setColor(new Color(0, 0, 0, 55));
            g.fill(new Ellipse2D.Double(px + 8, py + T - 9, T - 16, 7));
            int su = 4;
            sprite(g, STEVE, STEVE_PAL, px + (T - 8 * su) / 2, py + T - 12 * su - 1, su);

            if (game.won()) {
                g.setColor(new Color(20, 40, 10, 170));
                g.fillRect(ox, oy + h / 2 - 40, w, 80);
                g.setFont(new Font(Font.MONOSPACED, Font.BOLD, Math.max(16, Math.min(30, w / 14))));
                String t1 = "STEVE IS HOME!";
                String t2 = "Building a new maze...";
                FontMetrics fm = g.getFontMetrics();
                g.setColor(new Color(255, 230, 90));
                g.drawString(t1, ox + (w - fm.stringWidth(t1)) / 2, oy + h / 2 - 4);
                g.setFont(PIXEL);
                fm = g.getFontMetrics();
                g.setColor(Color.WHITE);
                g.drawString(t2, ox + (w - fm.stringWidth(t2)) / 2, oy + h / 2 + 24);
            }
            g.dispose();
        }

        private void sand(Graphics2D g, Maze m, int x, int y, int r, int c) {
            int u = T / 8;
            for (int j = 0; j < 8; j++) {
                for (int i = 0; i < 8; i++) {
                    g.setColor(shade(SAND, noise(r, c, i, j), 3));
                    g.fillRect(x + i * u, y + j * u, u, u);
                }
            }
            // Shadow under a wall above.
            if (r > 0 && !m.open(new Cell(r - 1, c))) {
                g.setColor(new Color(90, 60, 20, 70));
                g.fillRect(x, y, T, u);
            }
        }

        private void wall(Graphics2D g, Maze m, int x, int y, int r, int c) {
            int u = T / 8;
            boolean exposed = r + 1 >= m.height() || m.open(new Cell(r + 1, c));
            int grassRows = exposed ? 5 : 8;
            for (int j = 0; j < 8; j++) {
                for (int i = 0; i < 8; i++) {
                    Color col = j < grassRows ? shade(GRASS, noise(r, c, i, j), 6)
                            : shade(j == 7 ? DIRT.darker() : DIRT, noise(r, c, i, j), 5);
                    g.setColor(col);
                    g.fillRect(x + i * u, y + j * u, u, u);
                }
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