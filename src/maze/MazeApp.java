package maze;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.IntConsumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public final class MazeApp extends JPanel {
    static final Maze DEMO = new Maze("S..#...", ".#.#.#.", "...#.#.", ".#...#E", ".......");

    /** Jumlah level di menu Home. */
    private static final int TOTAL_LEVELS = 15;
    /** Berapa level untuk setiap dunia (tema). 15 level / 3 = 5 dunia. */
    private static final int LEVELS_PER_THEME = 3;
    /** Lama hint tampil (milidetik). */
    private static final int HINT_MS = 4000;
    /** Animasi peti (1 frame = 40 ms): mulai terangkat, terbuka penuh, dan kapan pop-up bintang muncul. */
    private static final int CHEST_OPEN_START = 16;
    private static final int CHEST_OPEN_END = 28;
    private static final int CHEST_KEY_START = CHEST_OPEN_START + 6;   // kunci mulai naik dari dalam peti
    private static final int CHEST_KEY_RISE = 14;                      // lama kunci naik (frame)
    private static final int CHEST_POPUP_AT = CHEST_OPEN_END + 40;     // beri waktu kunci melayang dulu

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

    // Rumah Steve: dipakai di peta level (level 15) dan layar pembuka.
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

    // Peti harta: tujuan di dalam maze. 10 x 8 piksel; baris 0-2 = tutup, baris 3-7 = badan.
    private static final String[] CHEST = {
        "DDDDDDDDDD",
        "DLGLLLLGLD",
        "DBGBBBBGBD",
        "DDDDGGDDDD",
        "DBGBGGBGBD",
        "DBGBGKBGBD",
        "DBGBBBBGBD",
        "DDDDDDDDDD"
    };
    private static final String[] CHEST_LID = java.util.Arrays.copyOfRange(CHEST, 0, 3);
    private static final String[] CHEST_BODY = java.util.Arrays.copyOfRange(CHEST, 3, 8);
    private static final Map<Character, Color> CHEST_PAL = Map.of(
        'D', new Color(60, 36, 16), 'L', new Color(176, 120, 60), 'B', new Color(130, 84, 40),
        'G', new Color(255, 205, 50), 'K', new Color(40, 26, 12));
    // Warna sisi dalam tutup peti (terlihat saat tutup sudah terangkat).
    private static final Map<Character, Color> CHEST_INSIDE_PAL = Map.of(
        'D', new Color(60, 36, 16), 'L', new Color(92, 58, 28), 'B', new Color(78, 48, 22),
        'G', new Color(255, 205, 50), 'K', new Color(40, 26, 12));

    // Kunci emas yang keluar dari peti saat terbuka. 6 x 11 piksel.
    private static final String[] KEY = {
        ".SGGS.",
        "SGHHGS",
        "GH..SG",
        "GH..SG",
        "SGHGGS",
        ".SGGS.",
        "..GS..",
        "..GS..",
        "..GGGG",
        "..GS..",
        "..GGGG"
    };
    private static final Map<Character, Color> KEY_PAL = Map.of(
        'G', new Color(255, 205, 50), 'H', new Color(255, 240, 150), 'S', new Color(200, 140, 20));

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

    // ---- dekorasi dinding per dunia ----
    private static final Color STEM = new Color(46, 120, 30);

    private static final String[] FLOWER = {
        ".PPP.",
        "PPYPP",
        ".PPP.",
        "..G..",
        ".GG..",
        "..G.."
    };
    private static final List<Map<Character, Color>> FLOWER_PALS = List.of(
        Map.of('P', new Color(220, 40, 40), 'Y', new Color(255, 220, 60), 'G', STEM),      // red poppy
        Map.of('P', new Color(255, 215, 40), 'Y', new Color(230, 130, 20), 'G', STEM),     // dandelion
        Map.of('P', new Color(70, 110, 230), 'Y', new Color(255, 255, 255), 'G', STEM));   // blue orchid

    private static final String[] CORAL = {
        "P...P",
        "P.P.P",
        "PPPPP",
        ".PPP.",
        "..P..",
        "..P.."
    };
    private static final List<Map<Character, Color>> CORAL_PALS = List.of(
        Map.of('P', new Color(240, 100, 150)),
        Map.of('P', new Color(250, 140, 60)),
        Map.of('P', new Color(170, 90, 210)));

    private static final String[] CACTUS = {
        "..G..",
        "G.G.G",
        "GGGGG",
        "..G..",
        "..G..",
        "..G.."
    };
    private static final List<Map<Character, Color>> CACTUS_PALS = List.of(
        Map.of('G', new Color(52, 130, 52)),
        Map.of('G', new Color(80, 160, 70)),
        Map.of('G', new Color(40, 110, 60)));

    private static final String[] SPRUCE = {
        "..W..",
        ".WGW.",
        ".GGG.",
        "WGGGW",
        "GGGGG",
        "..B.."
    };
    private static final List<Map<Character, Color>> SPRUCE_PALS = List.of(
        Map.of('W', new Color(245, 250, 255), 'G', new Color(36, 100, 60), 'B', new Color(95, 65, 35)),
        Map.of('W', new Color(235, 245, 255), 'G', new Color(50, 120, 80), 'B', new Color(95, 65, 35)),
        Map.of('W', new Color(250, 252, 255), 'G', new Color(28, 84, 70), 'B', new Color(80, 55, 30)));

    private static final String[] FUNGUS = {
        ".RRR.",
        "RRYRR",
        ".RRR.",
        "..S..",
        "..S..",
        "..S.."
    };
    private static final List<Map<Character, Color>> FUNGUS_PALS = List.of(
        Map.of('R', new Color(190, 40, 50), 'Y', new Color(255, 200, 80), 'S', new Color(110, 50, 50)),
        Map.of('R', new Color(30, 150, 150), 'Y', new Color(120, 255, 220), 'S', new Color(30, 90, 100)),
        Map.of('R', new Color(230, 110, 30), 'Y', new Color(255, 240, 120), 'S', new Color(120, 60, 30)));

    /** Satu dunia: warna lantai, dinding, latar, dan dekorasi. */
    private static final class Theme {
        final String name;
        final Color bg, text, floor, wallTop, wallSide, border, shadow;
        final int floorShade, topShade, sideShade;
        final boolean animated;
        final String[] decor;
        final List<Map<Character, Color>> decorPals;

        Theme(String name, Color bg, Color text, Color floor, int floorShade,
              Color wallTop, int topShade, Color wallSide, int sideShade,
              Color border, Color shadow, boolean animated,
              String[] decor, List<Map<Character, Color>> decorPals) {
            this.name = name;
            this.bg = bg;
            this.text = text;
            this.floor = floor;
            this.floorShade = floorShade;
            this.wallTop = wallTop;
            this.topShade = topShade;
            this.wallSide = wallSide;
            this.sideShade = sideShade;
            this.border = border;
            this.shadow = shadow;
            this.animated = animated;
            this.decor = decor;
            this.decorPals = decorPals;
        }
    }

    /** Urutan dunia: ganti tiap LEVELS_PER_THEME level. Tambah / ubah tema di sini. */
    private static final Theme[] THEMES = {
        new Theme("Grassland", CREAM, new Color(60, 40, 20),
                SAND, 3, GRASS, 6, DIRT, 5, WOOD_DARK, new Color(90, 60, 20, 70), false,
                FLOWER, FLOWER_PALS),
        new Theme("Ocean", new Color(222, 242, 248), new Color(20, 60, 95),
                new Color(228, 226, 186), 3, new Color(52, 122, 205), 7, new Color(26, 72, 150), 5,
                new Color(30, 80, 120), new Color(15, 50, 110, 80), true,
                CORAL, CORAL_PALS),
        new Theme("Desert", new Color(250, 236, 205), new Color(100, 58, 22),
                new Color(244, 226, 168), 3, new Color(208, 130, 72), 6, new Color(150, 88, 50), 5,
                new Color(130, 80, 40), new Color(110, 60, 20, 80), false,
                CACTUS, CACTUS_PALS),
        new Theme("Snow", new Color(232, 243, 252), new Color(35, 60, 90),
                new Color(240, 246, 252), 2, new Color(165, 212, 245), 5, new Color(92, 138, 190), 5,
                new Color(70, 110, 160), new Color(60, 90, 140, 70), false,
                SPRUCE, SPRUCE_PALS),
        new Theme("Nether", new Color(74, 38, 40), new Color(255, 225, 190),
                new Color(138, 50, 52), 4, new Color(46, 40, 54), 5, new Color(26, 22, 32), 4,
                new Color(50, 18, 18), new Color(30, 0, 0, 110), true,
                FUNGUS, FUNGUS_PALS)
    };

    private static Theme themeFor(int n) {
        return THEMES[((n - 1) / LEVELS_PER_THEME) % THEMES.length];
    }

    private GameState game;
    private Theme theme = THEMES[0];
    private final Board board = new Board();
    private final JLabel message = new JLabel(" ", SwingConstants.CENTER);
    private final SoundFx sound = new SoundFx();
    private final Random random = new Random();

    private List<Cell> hint = null;             // jalur terpendek (disorot), null = hint tidak aktif
    private Set<Cell> hintAll = null;           // semua sel yang bisa dijangkau dari posisi pemain
    private Timer hintTimer;                    // menghapus hint setelah HINT_MS
    private int level = 0;                      // 0-based; level yang tampil = level + 1
    private int unlocked = 1;                   // level tertinggi yang sudah terbuka (1..TOTAL_LEVELS)
    private IconButton resultBtn;               // tombol hasil, hanya tampil setelah menang
    private IconButton muteBtn;                 // tombol suara di bar permainan

    private final List<Cell> trail = new ArrayList<>();   // jalan yang dilalui pemain
    private List<Cell> bestPath = List.of();              // jalur terpendek (BFS) setelah menang
    private boolean showCompare;
    private int stars;

    private boolean showPopup;               // pop-up bintang di tengah papan

    // Peti yang terbuka di tempat setelah Steve sampai. chestFrame -1 = belum / tidak aktif.
    private Timer chestTimer;
    private int chestFrame = -1;
    private boolean popupPending;            // pop-up bintang otomatis muncul di akhir animasi

    private Runnable onHome = () -> { };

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

        // Satu baris ikon: gerak | hint, restart, maze baru, suara, home, (hasil saat menang)
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        bar.setOpaque(false);
        direction(bar, Glyph.LEFT, "Left (A)", "LEFT", "A", 0, -1);
        direction(bar, Glyph.UP, "Up (W)", "UP", "W", -1, 0);
        direction(bar, Glyph.DOWN, "Down (S)", "DOWN", "S", 1, 0);
        direction(bar, Glyph.RIGHT, "Right (D)", "RIGHT", "D", 0, 1);
        bar.add(Box.createHorizontalStrut(12));

        IconButton ask = new IconButton(Glyph.HINT, "Hint", 38);
        ask.addActionListener(e -> showHint());
        bar.add(ask);
        IconButton reset = new IconButton(Glyph.RESTART, "Restart level", 38);
        reset.addActionListener(e -> {
            cancelBurn();
            game().reset();
            resetRun();
            clearHint();
            sound.play("click");
            draw("Restarted.");
        });
        bar.add(reset);
        IconButton fresh = new IconButton(Glyph.DICE, "New random maze", 38);
        // forceRandom = true: Level 1 juga ikut diacak (bukan lagi memuat maze DEMO yang sama).
        fresh.addActionListener(e -> loadLevel(level + 1, true));
        bar.add(fresh);
        muteBtn = new IconButton(Glyph.SOUND_ON, "Sound on/off", 38);
        muteBtn.addActionListener(e -> toggleSound());
        bar.add(muteBtn);
        IconButton home = new IconButton(Glyph.HOME, "Home", 38);
        home.addActionListener(e -> leaveToHome());
        bar.add(home);
        resultBtn = new IconButton(Glyph.TROPHY, "Show result", 38);
        resultBtn.addActionListener(e -> {
            if (!game.won()) { draw("Finish the maze first."); return; }
            showCompare = false;
            setPopup(true);
            sound.play("click");
        });
        resultBtn.setVisible(false);
        bar.add(resultBtn);
        JPanel controls = bar;

        JPanel south = new JPanel(new BorderLayout(0, 6));
        south.setOpaque(false);
        south.add(controls, BorderLayout.NORTH);
        south.add(message, BorderLayout.SOUTH);

        add(new Banner(), BorderLayout.NORTH);
        add(board, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        new Timer(450, e -> {
            pulse = !pulse;
            if (hint != null || burning || !hazards.isEmpty() || theme.animated) board.repaint();
        }).start();
        resetRun();
        draw("Guide Steve to the treasure. Arrows / WASD / buttons.");
    }

    private GameState game() { return game; }

    /** Nyalakan / matikan suara; dipakai tombol di layar pembuka dan di bar permainan. */
    boolean toggleSound() {
        boolean on = sound.toggle();
        muteBtn.setGlyph(on ? Glyph.SOUND_ON : Glyph.SOUND_OFF);
        sound.play("click");
        return on;
    }

    /** Memainkan efek suara berdasarkan nama (click, level, win, ...). */
    void playSound(String name) { sound.play(name); }

    private void leaveToHome() {
        cancelBurn();
        clearHint();
        stopChest();
        sound.play("click");
        onHome.run();
    }

    private void applyTheme() {
        setBackground(theme.bg);
        message.setForeground(theme.text);
    }

    // ---- API untuk layar Home ----
    void setOnHome(Runnable r) { onHome = r; }
    int unlocked() { return unlocked; }
    void startLevel(int n) { loadLevel(Math.max(1, Math.min(n, unlocked))); }

    private void goNext() {
        if (!game.won()) { draw("Finish the maze first."); return; }
        int n = level + 2;
        if (n > TOTAL_LEVELS) { draw("You finished every level!"); return; }
        if (n > unlocked) { draw("Level " + n + " is still locked."); return; }
        loadLevel(n);
    }

    /** Sembunyikan pop-up supaya jejak pemain (oranye) dan jalur BFS (hijau) terlihat. */
    private void viewPath() {
        showCompare = true;
        setPopup(false);
        sound.play("click");
        draw("Green = shortest (BFS), Orange = your path. Press Result to go back.");
    }

    private void setPopup(boolean on) {
        showPopup = on;
        if (on) popupPending = false;
        board.popup.setVisible(on);
        if (resultBtn != null) {
            resultBtn.setVisible(game.won());
            if (resultBtn.getParent() != null) resultBtn.getParent().revalidate();
        }
        board.revalidate();
        board.repaint();
    }

    // ---- peti terbuka di tempat, lalu pop-up bintang muncul otomatis ----
    private void startChestOpening() {
        stopChest();
        chestFrame = 0;
        popupPending = true;
        sound.play("rattle");   // peti bergetar
        if (resultBtn != null) {
            resultBtn.setVisible(true);
            if (resultBtn.getParent() != null) resultBtn.getParent().revalidate();
        }
        chestTimer = new Timer(40, e -> {
            chestFrame++;
            if (chestFrame == CHEST_OPEN_START) sound.play("creak");   // tutup peti terangkat
            if (chestFrame == CHEST_KEY_START) sound.play("key");      // kunci muncul
            if (popupPending && chestFrame >= CHEST_POPUP_AT) {
                setPopup(true);
                sound.play("win");                                     // fanfare saat bintang tampil
            }
            board.repaint();
        });
        chestTimer.start();
    }

    private void stopChest() {
        if (chestTimer != null) { chestTimer.stop(); chestTimer = null; }
        chestFrame = -1;
        popupPending = false;
    }

    private static JButton button(String text) {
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

    private void direction(JPanel bar, Glyph glyph, String tip, String key, String altKey, int dr, int dc) {
        Action action = new AbstractAction(tip) {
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
        IconButton b = new IconButton(glyph, tip, 38);
        b.addActionListener(action);
        bar.add(b);
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), key);
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(altKey), key);
        getActionMap().put(key, action);
    }

    // ---- hint: semua jalur yang bisa dilewati (terpendek disorot), tampil beberapa detik ----
    private void showHint() {
        if (burning) return;
        if (game.won()) { draw("Already at the treasure."); return; }
        try {
            if (computeHint()) {
                restartHintTimer();
                sound.play("hint");
                draw("Blue orbs = every path you can take, green = shortest (" + hint.size()
                        + " steps). Gone in " + HINT_MS / 1000 + "s.");
            } else {
                clearHint();
                sound.play("bump");
                draw("No route to the treasure.");
            }
        } catch (UnsupportedOperationException unfinished) {
            draw(unfinished.getMessage());
        }
    }

    /** Hitung ulang hint dari posisi Steve sekarang. False jika tidak ada rute. */
    private boolean computeHint() {
        List<Cell> route = game.route();
        if (route.size() <= 1) return false;
        hint = new ArrayList<>(route.subList(1, route.size()));   // buang posisi Steve sendiri
        hintAll = reachable(game.maze(), game.player());
        return true;
    }

    /** Semua sel terbuka yang bisa dijangkau dari 'from'. */
    private static Set<Cell> reachable(Maze m, Cell from) {
        Set<Cell> seen = new HashSet<>();
        ArrayDeque<Cell> queue = new ArrayDeque<>();
        seen.add(from);
        queue.add(from);
        while (!queue.isEmpty()) {
            Cell cur = queue.poll();
            for (Cell n : m.neighbours(cur)) {
                if (seen.add(n)) queue.add(n);
            }
        }
        return seen;
    }

    private void restartHintTimer() {
        if (hintTimer != null) hintTimer.stop();
        hintTimer = new Timer(HINT_MS, e -> { hint = null; hintAll = null; board.repaint(); });
        hintTimer.setRepeats(false);
        hintTimer.start();
    }

    private void clearHint() {
        hint = null;
        hintAll = null;
        if (hintTimer != null) { hintTimer.stop(); hintTimer = null; }
    }

    /** Selama hint aktif, hitung ulang tiap Steve melangkah (timer tidak diulang). */
    private void updateHint() {
        if (hint == null) return;
        try {
            if (!computeHint()) clearHint();
        } catch (UnsupportedOperationException e) {
            clearHint();
        }
    }

    // ---- run tracking, bintang, perbandingan ----
    private void resetRun() {
        trail.clear();
        trail.add(game.player());
        showCompare = false;
        stopChest();
        setPopup(false);
    }

    private void finishLevel() {
        bestPath = new BfsFinder().path(game.maze(), game.maze().start(), game.maze().exit());
        stars = calcStars(game.moves(), bestPath.size() - 1);

        // Level ini selesai -> buka level berikutnya (kalau ini level tertinggi yang terbuka).
        boolean newlyUnlocked = false;
        if (level + 1 == unlocked && unlocked < TOTAL_LEVELS) {
            unlocked++;
            newlyUnlocked = true;
        }

        clearHint();
        startChestOpening();   // peti terbuka di tempat; pop-up bintang muncul sendiri setelahnya
        draw(resultText() + (newlyUnlocked ? "  Level " + unlocked + " unlocked!" : ""));
    }

    private String resultText() {
        return "You got the key! Orange = your trail. Press Result for the summary.";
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
    /** Memuat level n dari menu / tombol Next: Level 1 = maze DEMO, level 2+ = maze acak. */
    private void loadLevel(int n) { loadLevel(n, false); }

    /**
     * Memuat level n (mulai dari 1).
     * @param forceRandom true = selalu pakai maze acak (dipakai tombol dadu), termasuk di Level 1.
     */
    private void loadLevel(int n, boolean forceRandom) {
        cancelBurn();
        level = n - 1;
        theme = themeFor(n);
        applyTheme();
        if (n == 1 && !forceRandom) {
            game = new GameState(DEMO, new BfsFinder());
            hazards = new HashSet<>();
            tntCells.clear();
        } else {
            int step = Math.max(0, n - 2);   // Level 1 diperlakukan sebagai ukuran terkecil (7 x 9)
            int h = Math.min(7 + 2 * (step / 2), 13);
            int w = Math.min(9 + 2 * (step / 2), 17);
            String[] previous = rows(game.maze());
            String[] rows;
            do {
                rows = MazeGenerator.generate(h, w, random);
            } while (java.util.Arrays.equals(rows, previous));
            game = new GameState(new Maze(rows), new BfsFinder());
            if (n == 1) {
                hazards = new HashSet<>();   // Level 1 tetap ramah pemula: tanpa api / TNT
                tntCells.clear();
            } else {
                hazards = placeHazards(game.maze(), Math.min(2 + level, 8));
            }
        }
        resetRun();
        clearHint();
        burns = 0;

        sound.play("level");
        board.revalidate();
        boolean newWorld = n > 1 && (n - 1) % LEVELS_PER_THEME == 0 && !forceRandom;
        draw(n == 1 ? "Guide Steve to the treasure."
                : newWorld ? theme.name + " world! Beware of fire and TNT."
                : "Level " + n + "! Beware of fire and TNT.");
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
        message.setText("Level " + (level + 1) + "   |   Moves " + game.moves()
                + (hazards.isEmpty() ? "" : "   |   Burns " + burns) + "   |   " + feedback);
        board.repaint();
    }

    // ---- hazards: fire and TNT ----
    private boolean isTnt(Cell c) { return tntCells.contains(c); }

    private void burn() {
        burning = true;
        burns++;
        clearHint();
        boolean tnt = isTnt(game.player());
        sound.play(tnt ? "explosion" : "burn");
        draw(tnt ? "BOOM! Steve got blasted!" : "Ouch! Steve is toast!");
        burnTimer = new Timer(1500, e -> {
            burning = false;
            game.reset();
            resetRun();
            clearHint();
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

        final Popup popup = new Popup();

        Board() {
            setOpaque(false);
            setLayout(new GridBagLayout());
            add(popup);   // di tengah papan, disembunyikan sampai peti selesai terbuka
        }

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
            g.setColor(theme.border);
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

            // Treasure chest at the exit (tertutup). Saat menang, peti digambar lagi di atas Steve.
            Cell ex = m.exit();
            int chestX = ox + ex.col() * T, chestY = oy + ex.row() * T;
            if (!game.won()) drawChest(g, chestX, chestY, -1);

            // Hint: semua jalur yang bisa dilewati (orb biru kecil), jalur terpendek disorot (orb hijau).
            if (hint != null && hintAll != null) {
                Set<Cell> onRoute = new HashSet<>(hint);
                for (Cell hc : hintAll) {
                    if (onRoute.contains(hc) || hc.equals(game.player()) || hazards.contains(hc)) continue;
                    orb(g, ox, oy, hc, k, 0.45, new Color(90, 200, 255, 55),
                            new Color(70, 170, 230), new Color(200, 240, 255));
                }
                for (int idx = 0; idx < hint.size(); idx++) {
                    boolean next = (idx == 0);                 // orb pertama dibuat lebih besar
                    orb(g, ox, oy, hint.get(idx), k, next ? 1.0 : 0.6, new Color(190, 255, 60, next ? 90 : 60),
                            new Color(150, 220, 30), new Color(235, 255, 140));
                }
            }

            // Setelah menang: jejak pemain selalu terlihat (oranye); Compare menambah jalur BFS (hijau).
            if (game.won()) {
                if (showCompare) drawRoute(g, bestPath, ox, oy, new Color(60, 200, 60, 150), T / 3f);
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

            // Menang: peti berada di depan Steve (Steve tampak berdiri di belakangnya) dan terbuka di tempat.
            if (game.won()) drawChest(g, chestX, chestY, chestFrame < 0 ? CHEST_OPEN_END : chestFrame);

            g.dispose();
        }

        /**
         * Peti di sel (x, y). frame < 0: tertutup dan diam. frame >= 0: animasi membuka di tempat
         * (bergetar, tutup terangkat, emas muncul dengan sinar dan percikan).
         */
        private void drawChest(Graphics2D g, int x, int y, int frame) {
            double u = T * 0.08, k = T / 48.0;
            double left = x + (T - 10 * u) / 2.0;
            double top = y + T * 0.30;           // agak ke bawah supaya kepala Steve tetap terlihat
            double bodyTop = top + 3 * u;
            double cx = x + T / 2.0;

            if (frame < 0) {
                sprite(g, CHEST, CHEST_PAL, left, top, u);
                // Kilau kecil di atas peti.
                g.setColor(new Color(255, 245, 170, pulse ? 230 : 120));
                int spx = (int) (x + T * 0.74), spy = (int) (y + T * 0.2);
                int sz = Math.max(2, T / 12);
                g.fillRect(spx - sz / 2, spy - sz * 2, sz, sz * 4);
                g.fillRect(spx - sz * 2, spy - sz / 2, sz * 4, sz);
                return;
            }

            boolean opened = frame >= CHEST_OPEN_END;
            // p: 0 = tertutup ... 1 = terbuka penuh
            double p = frame <= CHEST_OPEN_START ? 0
                    : Math.min(1.0, (frame - CHEST_OPEN_START) / (double) (CHEST_OPEN_END - CHEST_OPEN_START));
            double shake = frame < CHEST_OPEN_START ? Math.sin(frame * 1.7) * (1 + frame / 5.0) * k : 0;
            double gold = p * 1.8 * u;   // tinggi tumpukan emas

            // Sinar cahaya dari dalam peti.
            if (p > 0) {
                double glow = opened ? 0.8 + 0.2 * Math.sin(frame * 0.35) : p;
                double oy = bodyTop - gold;
                for (int i = -3; i <= 3; i++) {
                    double ang = -Math.PI / 2 + i * 0.3, len = 9 * u * glow;
                    Path2D.Double ray = new Path2D.Double();
                    ray.moveTo(cx, oy);
                    ray.lineTo(cx + Math.cos(ang - 0.08) * len, oy + Math.sin(ang - 0.08) * len);
                    ray.lineTo(cx + Math.cos(ang + 0.08) * len, oy + Math.sin(ang + 0.08) * len);
                    ray.closePath();
                    g.setColor(new Color(255, 230, 100, (int) (75 * glow)));
                    g.fill(ray);
                }
            }

            // Badan peti.
            sprite(g, CHEST_BODY, CHEST_PAL, left + shake, bodyTop, u);
            if (p > 0) {
                // Tumpukan emas, lalu tutup peti yang terangkat dan memipih.
                int gx = (int) (left + u), gw = (int) (8 * u), gh = (int) gold;
                g.setColor(new Color(235, 165, 30));
                g.fillRect(gx, (int) (bodyTop - gold), gw, gh);
                g.setColor(new Color(255, 225, 80));
                g.fillRect(gx, (int) (bodyTop - gold), gw, Math.max(1, gh / 3));

                Graphics2D lg = (Graphics2D) g.create();
                lg.translate(left, bodyTop - gold);
                lg.scale(1, 1 - 0.6 * p);
                sprite(lg, CHEST_LID, p > 0.5 ? CHEST_INSIDE_PAL : CHEST_PAL, 0, -3 * u, u);
                lg.dispose();
            } else {
                sprite(g, CHEST_LID, CHEST_PAL, left + shake, top, u);
            }

            // Kunci keluar dari peti: naik dari tumpukan emas, lalu melayang dan berputar pelan.
            if (frame >= CHEST_KEY_START) {
                double uk = T * 0.06, keyH = KEY.length * uk;
                double r = Math.min(1.0, (frame - CHEST_KEY_START) / (double) CHEST_KEY_RISE);
                double ease = 1 - (1 - r) * (1 - r);
                double lineY = bodyTop - gold;   // kunci hanya terlihat di atas garis ini
                double bob = r >= 1 ? Math.sin(frame * 0.2) * T * 0.02 : 0;
                double bottomY = lineY + keyH * (1 - ease) - ease * T * 0.2 - bob;
                double keyTop = bottomY - keyH;
                double spin = r >= 1
                        ? 0.3 + 0.7 * Math.abs(Math.cos((frame - CHEST_KEY_START - CHEST_KEY_RISE) * 0.12))
                        : 1.0;

                Graphics2D kg = (Graphics2D) g.create();
                kg.clipRect(x - T, (int) (keyTop - T), 3 * T, (int) (lineY - keyTop + T));
                // Cahaya di belakang kunci.
                double glowR = T * (0.35 + 0.05 * Math.sin(frame * 0.3));
                kg.setColor(new Color(255, 235, 120, (int) (80 * ease)));
                kg.fill(new Ellipse2D.Double(cx - glowR, keyTop + keyH / 2 - glowR, 2 * glowR, 2 * glowR));
                kg.translate(cx, 0);
                kg.scale(spin, 1);
                sprite(kg, KEY, KEY_PAL, -3 * uk, keyTop, uk);
                kg.dispose();
            }

            // Percikan emas naik ke atas setelah peti terbuka.
            if (opened) {
                double reach = 10 * u;
                for (int i = 0; i < 10; i++) {
                    double t = ((frame * 1.5 + i * 19) % 80) / 80.0;
                    double sx = cx + Math.sin(i * 2.4 + frame * 0.06) * (2 + 0.55 * i) * u;
                    double sy = bodyTop - gold - 0.5 * u - t * reach;
                    int a = (int) (255 * (1 - t));
                    g.setColor(i % 2 == 0 ? new Color(255, 240, 140, a) : new Color(255, 255, 255, a));
                    int s = Math.max(2, (int) (u * (i % 3 == 0 ? 0.6 : 0.4)));
                    g.fillRect((int) sx - s / 2, (int) sy - s / 2, s, s);
                }
            }
        }

        private void orb(Graphics2D g, int ox, int oy, Cell c, double k, double scale,
                         Color glow, Color body, Color shine) {
            int cx = ox + c.col() * T + T / 2, cy = oy + c.row() * T + T / 2;
            double d = (pulse ? 20 : 16) * k * scale;
            g.setColor(glow);
            g.fill(new Ellipse2D.Double(cx - d, cy - d, 2 * d, 2 * d));
            g.setColor(body);
            g.fill(new Ellipse2D.Double(cx - 9 * k * scale, cy - 9 * k * scale, 18 * k * scale, 18 * k * scale));
            g.setColor(shine);
            g.fill(new Ellipse2D.Double(cx - 5 * k * scale, cy - 6 * k * scale, 7 * k * scale, 7 * k * scale));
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
                for (int i = 0; i < 8; i++) px(g, x, y, i, j, shade(theme.floor, noise(r, c, i, j), theme.floorShade));
            }
            // Shadow under a wall above.
            if (r > 0 && !m.open(new Cell(r - 1, c))) {
                g.setColor(theme.shadow);
                g.fillRect(x, y, T, Math.max(2, T / 8));
            }
        }

        private void wall(Graphics2D g, Maze m, int x, int y, int r, int c) {
            boolean exposed = r + 1 >= m.height() || m.open(new Cell(r + 1, c));
            int grassRows = exposed ? 5 : 8;
            int shift = theme.animated && pulse ? 8 : 0;   // dunia beranimasi: permukaan dinding berkilau
            for (int j = 0; j < 8; j++) {
                for (int i = 0; i < 8; i++) {
                    Color col = j < grassRows
                            ? shade(theme.wallTop, noise(r, c, i, j + shift), theme.topShade)
                            : shade(j == 7 ? theme.wallSide.darker() : theme.wallSide, noise(r, c, i, j), theme.sideShade);
                    px(g, x, y, i, j, col);
                }
            }
            // Decoration growing on top (stable per cell, roughly one wall in three).
            if (noise(r, c, 6, 6) < 3) {
                double u = T / 16.0;
                double dw = theme.decor[0].length();
                double off = (noise(r, c, 1, 6) - 3) * T / 40.0;
                sprite(g, theme.decor, theme.decorPals.get(noise(r, c, 3, 5) % theme.decorPals.size()),
                        x + (T - dw * u) / 2 + off, y + T / 8.0, u);
            }
        }
    }

    private enum Glyph { UP, DOWN, LEFT, RIGHT, HINT, RESTART, DICE, SOUND_ON, SOUND_OFF, HOME, TROPHY, NEXT, PATH, PLAY }

    /** Tombol persegi bergaya Minecraft dengan ikon yang digambar lewat kode (tanpa file gambar). */
    private static final class IconButton extends JButton {
        private Glyph glyph;
        private final int size;

        IconButton(Glyph glyph, String tip, int size) {
            this.glyph = glyph;
            this.size = size;
            setToolTipText(tip);
            setFocusable(false);        // supaya panah/WASD tetap berfungsi
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setRolloverEnabled(true);
            setPreferredSize(new Dimension(size, size));
            getAccessibleContext().setAccessibleName(tip);
        }

        void setGlyph(Glyph g) { glyph = g; repaint(); }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            ButtonModel m = getModel();
            Color base = new Color(110, 170, 60);
            g.setColor(m.isPressed() ? base.darker() : m.isRollover() ? new Color(135, 195, 80) : base);
            g.fillRect(0, 0, size, size);
            g.setColor(new Color(255, 255, 255, 40));
            g.fillRect(2, 2, size - 4, size / 3);
            g.setColor(WOOD_DARK);
            g.setStroke(new BasicStroke(2));
            g.drawRect(1, 1, size - 3, size - 3);
            g.translate(size / 2.0, size / 2.0 + (m.isPressed() ? 1 : 0));
            g.scale(size / 28.0, size / 28.0);
            drawGlyph(g, glyph);
            g.dispose();
        }
    }

    /** Ikon digambar di sistem koordinat -10..10 yang berpusat di tengah tombol. */
    private static void drawGlyph(Graphics2D g, Glyph k) {
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (k) {
            case UP, RIGHT, DOWN, LEFT -> {
                double rot = k == Glyph.UP ? 0 : k == Glyph.RIGHT ? Math.PI / 2
                        : k == Glyph.DOWN ? Math.PI : -Math.PI / 2;
                g.rotate(rot);
                Path2D.Double p = new Path2D.Double();
                p.moveTo(0, -9); p.lineTo(9, 1); p.lineTo(4, 1); p.lineTo(4, 9);
                p.lineTo(-4, 9); p.lineTo(-4, 1); p.lineTo(-9, 1); p.closePath();
                g.fill(p);
            }
            case HINT -> {
                g.setColor(new Color(255, 225, 70));
                g.fill(new Ellipse2D.Double(-7, -10, 14, 14));
                g.setColor(new Color(255, 255, 200));
                g.fill(new Ellipse2D.Double(-4, -8, 5, 5));
                g.setColor(Color.WHITE);
                g.fillRoundRect(-4, 4, 8, 3, 2, 2);
                g.fillRoundRect(-3, 8, 6, 3, 2, 2);
            }
            case RESTART -> {
                g.draw(new Arc2D.Double(-8, -8, 16, 16, 90, 270, Arc2D.OPEN));
                Path2D.Double a = new Path2D.Double();
                a.moveTo(8, -6); a.lineTo(3.5, 0.5); a.lineTo(12.5, 0.5); a.closePath();
                g.fill(a);
            }
            case DICE -> {
                g.fillRoundRect(-9, -9, 18, 18, 5, 5);
                g.setColor(new Color(60, 110, 30));
                double[][] pips = {{-4, -4}, {4, 4}, {0, 0}, {4, -4}, {-4, 4}};
                for (double[] d : pips) g.fill(new Ellipse2D.Double(d[0] - 1.8, d[1] - 1.8, 3.6, 3.6));
            }
            case SOUND_ON, SOUND_OFF -> {
                Path2D.Double sp = new Path2D.Double();
                sp.moveTo(-10, -3); sp.lineTo(-6, -3); sp.lineTo(-1, -8); sp.lineTo(-1, 8);
                sp.lineTo(-6, 3); sp.lineTo(-10, 3); sp.closePath();
                g.fill(sp);
                if (k == Glyph.SOUND_ON) {
                    g.draw(new Arc2D.Double(-4, -5, 10, 10, -50, 100, Arc2D.OPEN));
                    g.draw(new Arc2D.Double(-8, -9, 18, 18, -50, 100, Arc2D.OPEN));
                } else {
                    g.setColor(new Color(255, 120, 110));
                    g.draw(new Line2D.Double(3, -4, 10, 4));
                    g.draw(new Line2D.Double(10, -4, 3, 4));
                }
            }
            case HOME -> {
                Path2D.Double roof = new Path2D.Double();
                roof.moveTo(-11, 0); roof.lineTo(0, -10); roof.lineTo(11, 0); roof.closePath();
                g.fill(roof);
                g.fillRect(-7, 0, 14, 10);
                g.setColor(new Color(110, 170, 60));
                g.fillRect(-2, 3, 4, 7);
            }
            case TROPHY -> {
                g.setColor(new Color(255, 215, 40));
                Path2D.Double cup = new Path2D.Double();
                cup.moveTo(-6, -9); cup.lineTo(6, -9); cup.lineTo(5, 0); cup.lineTo(0, 3);
                cup.lineTo(-5, 0); cup.closePath();
                g.fill(cup);
                g.draw(new Arc2D.Double(-11, -8, 8, 8, 90, 180, Arc2D.OPEN));
                g.draw(new Arc2D.Double(3, -8, 8, 8, -90, 180, Arc2D.OPEN));
                g.fillRect(-1, 3, 2, 4);
                g.fillRect(-5, 7, 10, 3);
            }
            case NEXT -> {
                Path2D.Double a = new Path2D.Double();
                a.moveTo(-10, -8); a.lineTo(-1, 0); a.lineTo(-10, 8); a.closePath();
                Path2D.Double b = new Path2D.Double();
                b.moveTo(0, -8); b.lineTo(9, 0); b.lineTo(0, 8); b.closePath();
                g.fill(a);
                g.fill(b);
            }
            case PATH -> {
                Path2D.Double z = new Path2D.Double();
                z.moveTo(-8, 8); z.lineTo(-8, 1); z.lineTo(2, 1); z.lineTo(2, -6); z.lineTo(8, -6);
                g.draw(z);
                g.setColor(new Color(255, 215, 40));
                g.fill(new Ellipse2D.Double(5, -9, 6, 6));
                g.setColor(new Color(190, 255, 60));
                g.fill(new Ellipse2D.Double(-11, 5, 6, 6));
            }
            case PLAY -> {
                Path2D.Double t = new Path2D.Double();
                t.moveTo(-6, -9); t.lineTo(9, 0); t.lineTo(-6, 9); t.closePath();
                g.fill(t);
            }
        }
    }

    /** Isi pop-up: judul, bintang, langkah pemain vs langkah terbaik (BFS). */
    private final class WinInfo extends JComponent {
        WinInfo() { setPreferredSize(new Dimension(320, 100)); }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 24));
            FontMetrics fm = g.getFontMetrics();
            String title = "LEVEL COMPLETE!";
            g.setColor(new Color(255, 230, 90));
            g.drawString(title, (w - fm.stringWidth(title)) / 2, 30);
            double r = 14, step = r * 2.5;
            for (int i = 0; i < 5; i++) star(g, w / 2.0 + (i - 2) * step, 60, r, i < stars);
            g.setFont(PIXEL);
            fm = g.getFontMetrics();
            String info = game.moves() + " moves | best " + Math.max(0, bestPath.size() - 1);
            g.setColor(Color.WHITE);
            g.drawString(info, (w - fm.stringWidth(info)) / 2, 94);
            g.dispose();
        }
    }

    /** Pop-up bintang di tengah papan: info + tombol Home / Replay / View Path / Next Level. */
    private final class Popup extends JPanel {
        Popup() {
            super(new BorderLayout(0, 8));
            setOpaque(false);
            setBorder(new EmptyBorder(12, 16, 14, 16));
            add(new WinInfo(), BorderLayout.CENTER);

            IconButton home = new IconButton(Glyph.HOME, "Home", 52);
            home.addActionListener(e -> leaveToHome());
            IconButton replay = new IconButton(Glyph.RESTART, "Replay level", 52);
            replay.addActionListener(e -> {
                game.reset();
                resetRun();
                clearHint();
                sound.play("click");
                draw("Replay! Try to match the best path.");
            });
            IconButton path = new IconButton(Glyph.PATH, "Your path vs shortest path", 52);
            path.addActionListener(e -> viewPath());
            IconButton next = new IconButton(Glyph.NEXT, "Next level", 52);
            next.addActionListener(e -> goNext());
            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
            buttons.setOpaque(false);
            buttons.add(home);
            buttons.add(replay);
            buttons.add(path);
            buttons.add(next);
            add(buttons, BorderLayout.SOUTH);
            setVisible(false);
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setColor(new Color(20, 40, 10, 215));
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(WOOD_DARK);
            g.setStroke(new BasicStroke(4));
            g.drawRect(2, 2, getWidth() - 5, getHeight() - 5);
            g.dispose();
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
            String sub = "Find the treasure.";
            g.setColor(new Color(40, 110, 40));
            g.drawString(sub, cx - fm.stringWidth(sub) / 2, 58);
            g.dispose();
        }
    }

    /** Layar pembuka: pemandangan bergerak + tombol START yang membuka peta level. */
    private static final class Intro extends JPanel {
        private static final String[] CLOUD = {
            "..WWW...",
            ".WWWWWW.",
            "WWWWWWWW"
        };
        private static final Map<Character, Color> CLOUD_PAL = Map.of('W', new Color(255, 255, 255, 235));

        private final MazeApp app;
        private final IconButton mute;
        private Runnable onStart = () -> { };
        private final Rectangle startBtn = new Rectangle();
        private boolean hover, pressed, pulse;
        private int tick;

        Intro(MazeApp app) {
            this.app = app;
            setLayout(null);
            setPreferredSize(new Dimension(784, 560));
            setBackground(CREAM);

            // Tombol suara di pojok kanan bawah (posisinya diatur di doLayout).
            IconButton mb = new IconButton(Glyph.SOUND_ON, "Sound on/off", 38);
            mb.addActionListener(e -> {
                boolean on = app.toggleSound();
                mb.setGlyph(on ? Glyph.SOUND_ON : Glyph.SOUND_OFF);
            });
            mute = mb;
            add(mute);
            new Timer(60, e -> {
                tick++;
                pulse = (tick / 8) % 2 == 0;
                if (isShowing()) repaint();
            }).start();

            addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
                @Override public void mouseMoved(java.awt.event.MouseEvent e) {
                    boolean in = startBtn.contains(e.getPoint());
                    if (in != hover) {
                        hover = in;
                        setCursor(in ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
                        repaint();
                    }
                }
            });
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mousePressed(java.awt.event.MouseEvent e) {
                    if (startBtn.contains(e.getPoint())) { pressed = true; repaint(); }
                }
                @Override public void mouseReleased(java.awt.event.MouseEvent e) {
                    boolean fire = pressed && startBtn.contains(e.getPoint());
                    pressed = false;
                    repaint();
                    if (fire) { app.playSound("start"); onStart.run(); }
                }
                @Override public void mouseExited(java.awt.event.MouseEvent e) {
                    hover = false;
                    pressed = false;
                    repaint();
                }
            });

            // ENTER atau SPASI juga memulai.
            Action go = new AbstractAction() {
                public void actionPerformed(ActionEvent e) { app.playSound("start"); onStart.run(); }
            };
            getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ENTER"), "start");
            getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("SPACE"), "start");
            getActionMap().put("start", go);
        }

        void setOnStart(Runnable r) { onStart = r; }

        @Override public void doLayout() {
            mute.setBounds(getWidth() - 52, getHeight() - 52, 38, 38);
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            int groundY = (int) (h * 0.72);
            double U = Math.max(4, Math.min(w / 90.0, h / 62.0));   // satuan piksel adegan

            // Langit berundak.
            int band = 14;
            for (int y = 0; y < groundY; y += band) {
                float t = Math.min(1f, y / (float) groundY);
                g.setColor(new Color(Math.round(120 + 100 * t), Math.round(190 + 45 * t), 250));
                g.fillRect(0, y, w, band);
            }

            // Matahari kotak.
            int sunS = (int) (U * 6), sunX = (int) (w * 0.84), sunY = (int) (h * 0.07);
            g.setColor(new Color(255, 240, 150, 110));
            g.fillRect(sunX - sunS / 3, sunY - sunS / 3, sunS * 5 / 3, sunS * 5 / 3);
            g.setColor(new Color(255, 225, 70));
            g.fillRect(sunX, sunY, sunS, sunS);
            g.setColor(new Color(255, 245, 160));
            g.fillRect(sunX + sunS / 6, sunY + sunS / 6, sunS * 2 / 3, sunS * 2 / 3);

            // Awan melintas.
            double span = w + 24 * U;
            for (int i = 0; i < 5; i++) {
                double cx = ((tick * (0.6 + 0.15 * i) + i * span / 5) % span) - 12 * U;
                double cy = h * (0.18 + 0.10 * (i % 3));
                sprite(g, CLOUD, CLOUD_PAL, cx, cy, U * (1.2 + 0.2 * (i % 3)));
            }

            // Tanah: 2 baris rumput, sisanya tanah.
            int cell = Math.max(12, (int) (U * 2));
            for (int r = 0; groundY + r * cell < h; r++) {
                for (int c = 0; c * cell < w; c++) {
                    Color col = r < 2 ? shade(GRASS, noise(r, c, 4, 4), 7)
                            : shade(r == 2 ? DIRT.darker() : DIRT, noise(r, c, 4, 4), 6);
                    g.setColor(col);
                    g.fillRect(c * cell, groundY + r * cell, cell, cell);
                }
            }
            int footY = groundY + (int) (cell * 1.1);

            // Bunga di rumput.
            double fu = U * 0.8;
            for (int i = 0; i < 14; i++) {
                int fx = (int) (w * ((i * 37 % 100) / 100.0));
                int fy = footY - (int) (cell * 0.2) + (i % 3) * cell / 2;
                sprite(g, FLOWER, FLOWER_PALS.get(i % 3), fx, fy - 6 * fu, fu);
            }

            // Pohon belakang (lebih kecil).
            double bu = U * 1.3;
            sprite(g, Home.TREE, Home.TREE_PAL, w * 0.36 - 3.5 * bu, footY - 7 * bu, bu);

            // Rumah Steve.
            double hu = U * 1.5;
            sprite(g, HOUSE, HOUSE_PAL, w * 0.76 - 5 * hu, footY - 8 * hu, hu);

            // Peti harta berkilau.
            double cu = U * 0.9;
            double chx = w * 0.52 - 5 * cu, chy = footY - 8 * cu;
            sprite(g, CHEST, CHEST_PAL, chx, chy, cu);
            g.setColor(new Color(255, 245, 170, pulse ? 230 : 110));
            int ssz = Math.max(3, (int) (cu * 1.2));
            int scx = (int) (chx + 8.5 * cu), scy = (int) (chy - cu);
            g.fillRect(scx - ssz / 2, scy - ssz * 2, ssz, ssz * 4);
            g.fillRect(scx - ssz * 2, scy - ssz / 2, ssz * 4, ssz);

            // Steve berjalan di tempat (naik-turun).
            double su = U;
            double bob = Math.abs(Math.sin(tick * 0.25)) * su * 0.6;
            double sx = w * 0.22 - 4 * su;
            g.setColor(new Color(0, 0, 0, 60));
            g.fill(new Ellipse2D.Double(sx - su * 0.5, footY - su * 0.6, 9 * su, 1.6 * su));
            sprite(g, STEVE, STEVE_PAL, sx, footY - 12 * su - bob, su);

            // Pohon depan di tepi kanan-kiri.
            double tu = U * 1.8;
            sprite(g, Home.TREE, Home.TREE_PAL, w * 0.05 - 3.5 * tu, footY - 7 * tu + cell * 0.3, tu);
            sprite(g, Home.TREE, Home.TREE_PAL, w * 0.93 - 3.5 * tu, footY - 7 * tu + cell * 0.3, tu);

            // Papan judul.
            int bw = (int) Math.min(w * 0.72, 700), bh = (int) Math.max(90, U * 12);
            int bx = (w - bw) / 2 + 30, by = (int) (h * 0.05);
            g.setColor(DIRT);
            g.fillRect(bx - 56, by + 20, 44, 38);
            g.setColor(GRASS);
            g.fillRect(bx - 56, by + 10, 44, 18);
            g.setColor(WOOD_LIGHT);
            g.fillRect(bx, by, bw, bh);
            g.setColor(WOOD_DARK);
            g.setStroke(new BasicStroke(5));
            g.drawRect(bx + 2, by + 2, bw - 5, bh - 5);
            g.setStroke(new BasicStroke(1));
            int tcx = bx + bw / 2;
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, (int) Math.max(30, Math.min(64, bh * 0.55))));
            FontMetrics fm = g.getFontMetrics();
            String title = "HELP STEVE";
            g.setColor(new Color(200, 170, 110));
            g.drawString(title, tcx - fm.stringWidth(title) / 2 + 3, by + (int) (bh * 0.58) + 3);
            g.setColor(new Color(60, 40, 20));
            g.drawString(title, tcx - fm.stringWidth(title) / 2, by + (int) (bh * 0.58));
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 18));
            fm = g.getFontMetrics();
            String sub = "Find the way home.";
            g.setColor(new Color(40, 110, 40));
            g.drawString(sub, tcx - fm.stringWidth(sub) / 2, by + (int) (bh * 0.87));

            // Tombol START.
            int bwid = (int) Math.max(200, Math.min(300, w * 0.32)) + (pulse ? 8 : 0);
            int bhei = 70 + (pulse ? 4 : 0);
            int sbx = (w - bwid) / 2, sby = (int) (h * 0.40) - (pulse ? 2 : 0);
            startBtn.setBounds(sbx, sby, bwid, bhei);
            g.setColor(new Color(0, 0, 0, 70));
            g.fillRect(sbx + 5, sby + 7, bwid, bhei);
            Color base = new Color(110, 170, 60);
            g.setColor(pressed ? base.darker() : hover ? new Color(135, 195, 80) : base);
            g.fillRect(sbx, sby, bwid, bhei);
            g.setColor(new Color(255, 255, 255, 45));
            g.fillRect(sbx + 4, sby + 4, bwid - 8, bhei / 3);
            g.setColor(new Color(0, 0, 0, 40));
            g.fillRect(sbx + 4, sby + bhei - 12, bwid - 8, 8);
            g.setColor(WOOD_DARK);
            g.setStroke(new BasicStroke(5));
            g.drawRect(sbx + 2, sby + 2, bwid - 5, bhei - 5);
            g.setStroke(new BasicStroke(1));
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 38));
            fm = g.getFontMetrics();
            String label = "START";
            int tx = sbx + (bwid - fm.stringWidth(label)) / 2;
            int ty = sby + (bhei + fm.getAscent()) / 2 - 4 + (pressed ? 2 : 0);
            g.setColor(new Color(40, 70, 20));
            g.drawString(label, tx + 3, ty + 3);
            g.setColor(Color.WHITE);
            g.drawString(label, tx, ty);

            // Petunjuk kedip di bawah tombol.
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
            fm = g.getFontMetrics();
            String press = "Click START or press ENTER";
            g.setColor(new Color(30, 60, 100, pulse ? 255 : 130));
            g.drawString(press, (w - fm.stringWidth(press)) / 2, sby + bhei + 28);

            // Petunjuk kontrol di atas tanah.
            String help = "Arrows / WASD to move   |   Avoid fire and TNT";
            g.setColor(new Color(255, 255, 255, 215));
            g.drawString(help, (w - fm.stringWidth(help)) / 2, h - 16);
            g.dispose();
        }
    }

    /** Layar beranda: peta taman. Level = batu pijakan di jalan setapak menuju rumah Steve. */
    private static final class Home extends JPanel {
        private static final String[] TREE = {
            "..LLL..",
            ".LLGLL.",
            "LLGLLGL",
            "LGLLLGL",
            ".LLGLL.",
            "...B...",
            "...B..."
        };
        private static final Map<Character, Color> TREE_PAL = Map.of(
            'L', new Color(70, 155, 50), 'G', new Color(44, 118, 36), 'B', new Color(105, 72, 40));

        private static final String[] BUSH = {
            ".LLLLL.",
            "LLRLLLL",
            "LLLLLRL",
            "GGGGGGG"
        };
        private static final Map<Character, Color> BUSH_PAL = Map.of(
            'L', new Color(60, 145, 45), 'G', new Color(40, 105, 32), 'R', new Color(215, 45, 55));
        private static final String[] MUSHROOM = {
            ".RRR.",
            "RWRRR",
            "RRRWR",
            "..S..",
            "..S.."
        };
        private static final Map<Character, Color> MUSHROOM_PAL = Map.of(
            'R', new Color(210, 50, 40), 'W', Color.WHITE, 'S', new Color(232, 222, 200));
        private static final String[] PUMPKIN = {
            "..S...",
            ".OOOO.",
            "OOOOOO",
            "OOOOOO",
            ".OOOO."
        };
        private static final Map<Character, Color> PUMPKIN_PAL = Map.of(
            'O', new Color(228, 128, 30), 'S', new Color(50, 100, 25));
        private static final String[] TUFT = {
            "..G..",
            "G.G.G",
            "GGGGG"
        };
        private static final Map<Character, Color> TUFT_PAL = Map.of('G', new Color(48, 128, 38));
        private static final String[] SHEEP = {
            "..WWWW...",
            ".WWWWWWSS",
            "WWWWWWWSK",
            "WWWWWWWSS",
            ".WWWWWW..",
            "..L..L..."
        };
        private static final String[] SHEEP_FLIP = flip(SHEEP);
        private static final Map<Character, Color> SHEEP_PAL = Map.of(
            'W', new Color(240, 240, 240), 'S', new Color(200, 170, 140),
            'K', new Color(40, 40, 40), 'L', new Color(90, 90, 90));
        private static final String[] CHICKEN = {
            "...RR.",
            "..WWWY",
            "WWWWW.",
            "WWWWW.",
            ".WWW..",
            "..O.O."
        };
        private static final String[] CHICKEN_FLIP = flip(CHICKEN);
        private static final Map<Character, Color> CHICKEN_PAL = Map.of(
            'R', new Color(215, 40, 40), 'W', new Color(250, 250, 245),
            'Y', new Color(250, 190, 40), 'O', new Color(230, 140, 30));

        private final MazeApp app;
        private final MapView map = new MapView();
        private final JLabel info = new JLabel(" ", SwingConstants.CENTER);
        private IntConsumer onPlay = n -> { };

        Home(MazeApp app) {
            super(new BorderLayout(8, 8));
            this.app = app;
            setBackground(CREAM);
            setBorder(new EmptyBorder(12, 12, 12, 12));

            JLabel title = new JLabel("SELECT LEVEL", SwingConstants.CENTER);
            title.setFont(new Font(Font.MONOSPACED, Font.BOLD, 22));
            title.setForeground(new Color(60, 40, 20));
            JPanel center = new JPanel(new BorderLayout(0, 8));
            center.setOpaque(false);
            center.add(title, BorderLayout.NORTH);
            center.add(map, BorderLayout.CENTER);

            // Tidak ada tombol Play: cukup klik batu level untuk masuk ke maze.
            info.setFont(PIXEL);
            info.setForeground(new Color(60, 40, 20));
            info.setBorder(new EmptyBorder(4, 0, 2, 0));

            add(new Banner(), BorderLayout.NORTH);
            add(center, BorderLayout.CENTER);
            add(info, BorderLayout.SOUTH);
            refresh();
        }

        void setOnPlay(IntConsumer c) { onPlay = c; }

        /** Perbarui teks dan peta sesuai progres terbaru. */
        void refresh() {
            int unlocked = app.unlocked();
            info.setText(unlocked >= TOTAL_LEVELS
                    ? "All levels unlocked! Click a level to play."
                    : "Click a level to play. Finish a level to unlock the next one.  (" + unlocked + "/" + TOTAL_LEVELS + ")");
            map.repaint();
        }

        private final class MapView extends JComponent {
            private int hover = -1;
            private boolean pulse;
            private int tick;

            MapView() {
                setPreferredSize(new Dimension(760, 400));
                new Timer(180, e -> { tick++; pulse = (tick / 2) % 2 == 0; repaint(); }).start();
                addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
                    @Override public void mouseMoved(java.awt.event.MouseEvent e) {
                        int n = hit(e.getX(), e.getY());
                        if (n != hover) {
                            hover = n;
                            setCursor(n > 0 && n <= app.unlocked()
                                    ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
                            repaint();
                        }
                    }
                });
                addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                        int n = hit(e.getX(), e.getY());
                        if (n < 0) return;
                        if (n <= app.unlocked()) onPlay.accept(n);
                        else info.setText("Level " + n + " is locked. Finish level " + (n - 1) + " first.");
                    }
                    @Override public void mouseExited(java.awt.event.MouseEvent e) { hover = -1; repaint(); }
                });
            }

            /** Titik tengah level n (1..TOTAL_LEVELS): jalan berkelok kiri-kanan, 5 batu per baris. */
            private Point center(int n) {
                int i = n - 1, row = i / 5, c = i % 5;
                if (row % 2 == 1) c = 4 - c;
                int mx = Math.max(60, getWidth() / 10), my = Math.max(72, getHeight() / 5);
                int x = mx + c * (getWidth() - 2 * mx) / 4;
                int y = my + row * (getHeight() - 2 * my) / 2 + (int) Math.round(Math.sin(i * 1.7) * 9);
                return new Point(x, y);
            }

            private int radius() {
                return Math.max(20, Math.min(34, Math.min(getWidth() / 24, getHeight() / 12)));
            }

            private int hit(int x, int y) {
                int r = radius();
                for (int n = 1; n <= TOTAL_LEVELS; n++) {
                    Point c = center(n);
                    if (Math.hypot(x - c.x, y - c.y) <= r + 6) return n;
                }
                return -1;
            }

            private boolean nearPath(double x, double y, double limit) {
                for (int n = 1; n < TOTAL_LEVELS; n++) {
                    Point a = center(n), b = center(n + 1);
                    double dx = b.x - a.x, dy = b.y - a.y;
                    double t = ((x - a.x) * dx + (y - a.y) * dy) / (dx * dx + dy * dy);
                    t = Math.max(0, Math.min(1, t));
                    if (Math.hypot(x - (a.x + t * dx), y - (a.y + t * dy)) < limit) return true;
                }
                return false;
            }

            private boolean inPond(List<int[]> ponds, int x, int y) {
                for (int[] q : ponds) {
                    double dx = (x - q[0]) / (q[2] + 14.0), dy = (y - q[1]) / (q[3] + 14.0);
                    if (dx * dx + dy * dy < 1) return true;
                }
                return false;
            }

            private void pond(Graphics2D g, int x, int y, int rx, int ry) {
                g.setColor(new Color(224, 208, 150));
                g.fill(new Ellipse2D.Double(x - rx - 5, y - ry - 5, 2 * rx + 10, 2 * ry + 10));
                g.setColor(new Color(58, 112, 215));
                g.fill(new Ellipse2D.Double(x - rx, y - ry, 2 * rx, 2 * ry));
                g.setColor(new Color(95, 155, 240));
                g.fill(new Ellipse2D.Double(x - rx * 0.6, y - ry * 0.6, rx * 1.2, ry * 0.7));
                g.setColor(new Color(60, 150, 50));
                g.fill(new Ellipse2D.Double(x + rx * 0.2, y, rx * 0.35, ry * 0.4));
                g.fill(new Ellipse2D.Double(x - rx * 0.6, y + ry * 0.2, rx * 0.3, ry * 0.35));
                g.setColor(new Color(255, 150, 190));
                g.fill(new Ellipse2D.Double(x + rx * 0.3, y + ry * 0.05, 5, 5));
                g.setColor(new Color(255, 255, 255, 110));
                g.setStroke(new BasicStroke(1.5f));
                double k = pulse ? 1.0 : 0.8;
                g.draw(new Ellipse2D.Double(x - rx * 0.45 * k, y - ry * 0.35 * k, rx * 0.9 * k, ry * 0.7 * k));
                g.setStroke(new BasicStroke(1));
            }

            private Path2D.Double polyline(int from, int to) {
                Path2D.Double p = new Path2D.Double();
                for (int n = from; n <= to; n++) {
                    Point c = center(n);
                    if (n == from) p.moveTo(c.x, c.y); else p.lineTo(c.x, c.y);
                }
                return p;
            }

            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight(), R = radius();
                int unlocked = app.unlocked();

                // Rumput.
                int cell = 12;
                for (int r = 0; r * cell < h; r++) {
                    for (int c = 0; c * cell < w; c++) {
                        g.setColor(shade(GRASS, noise(r, c, 0, 0), 5));
                        g.fillRect(c * cell, r * cell, cell, cell);
                    }
                }

                // Kolam kecil di area kosong.
                List<int[]> ponds = new ArrayList<>();   // x, y, rx, ry
                for (int gy = 1; gy * 60 < h - 60 && ponds.size() < 3; gy++) {
                    for (int gx = 1; gx * 60 < w - 60 && ponds.size() < 3; gx++) {
                        if (noise(gy, gx, 7, 7) != 0) continue;
                        int x = gx * 60, y = gy * 60;
                        if (nearPath(x, y, R * 2.9)) continue;
                        boolean apart = true;
                        for (int[] q : ponds) if (Math.hypot(q[0] - x, q[1] - y) < R * 6) apart = false;
                        if (apart) ponds.add(new int[]{x, y, (int) (R * 1.7), R});
                    }
                }
                for (int[] q : ponds) pond(g, q[0], q[1], q[2], q[3]);

                // Taman ramai: pohon, bunga, semak, jamur, labu, rumput, domba dan ayam.
                double U = R / 10.0;
                int cs = 30;
                for (int gy = 0; gy * cs < h - 34; gy++) {
                    for (int gx = 0; gx * cs < w; gx++) {
                        int n = noise(gy, gx, 2, 3), m = noise(gy, gx, 6, 2);
                        if (n > 5 && m != 0) continue;
                        int x = gx * cs + cs / 2 + (noise(gy, gx, 5, 1) - 3) * 4;
                        int y = gy * cs + cs / 2 + (noise(gy, gx, 1, 5) - 3) * 4;
                        if (x < 16 || x > w - 16) continue;
                        if (inPond(ponds, x, y)) continue;
                        if (nearPath(x, y, n == 0 ? R * 2.4 : R * 1.6)) continue;
                        boolean right = (noise(gy, gx, 3, 3) & 1) == 0;
                        double bob = pulse ? U : 0;
                        switch (n) {
                            case 0 -> sprite(g, TREE, TREE_PAL, x - 3.5 * U * 1.6, y - 6 * U * 1.6, U * 1.6);
                            case 1, 2 -> sprite(g, FLOWER, FLOWER_PALS.get(m % 3), x - 2.5 * U, y - 3 * U, U);
                            case 3 -> sprite(g, BUSH, BUSH_PAL, x - 3.5 * U * 1.1, y - 2 * U * 1.1, U * 1.1);
                            case 4 -> {
                                if (m < 4) sprite(g, MUSHROOM, MUSHROOM_PAL, x - 2.5 * U, y - 2.5 * U, U);
                                else sprite(g, PUMPKIN, PUMPKIN_PAL, x - 3 * U, y - 2.5 * U, U);
                            }
                            case 5 -> sprite(g, TUFT, TUFT_PAL, x - 2.5 * U, y - 1.5 * U, U);
                            case 6 -> sprite(g, right ? SHEEP : SHEEP_FLIP, SHEEP_PAL,
                                    x - 4.5 * U * 0.9, y - 3 * U * 0.9 - bob, U * 0.9);
                            default -> sprite(g, right ? CHICKEN : CHICKEN_FLIP, CHICKEN_PAL,
                                    x - 3 * U * 0.9, y - 3 * U * 0.9 - bob, U * 0.9);
                        }
                    }
                }

                // Pagar kayu di tepi bawah taman.
                int fy = h - 24;
                g.setColor(new Color(150, 105, 55));
                g.fillRect(0, fy + 6, w, 4);
                g.fillRect(0, fy + 15, w, 4);
                for (int x = 6; x < w; x += 28) {
                    g.setColor(new Color(120, 80, 40));
                    g.fillRect(x, fy, 6, 24);
                    g.setColor(new Color(175, 130, 75));
                    g.fillRect(x, fy, 6, 3);
                }

                // Jalan setapak: bagian yang sudah terbuka terang, sisanya pudar.
                float outer = R * 1.5f, inner = R * 1.15f;
                BasicStroke so = new BasicStroke(outer, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
                BasicStroke si = new BasicStroke(inner, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
                if (unlocked < TOTAL_LEVELS) {
                    Path2D.Double rest = polyline(unlocked, TOTAL_LEVELS);
                    g.setStroke(so);
                    g.setColor(new Color(134, 96, 67, 90));
                    g.draw(rest);
                    g.setStroke(si);
                    g.setColor(new Color(241, 227, 178, 90));
                    g.draw(rest);
                }
                if (unlocked > 1) {
                    Path2D.Double open = polyline(1, unlocked);
                    g.setStroke(so);
                    g.setColor(DIRT);
                    g.draw(open);
                    g.setStroke(si);
                    g.setColor(SAND);
                    g.draw(open);
                }
                g.setStroke(new BasicStroke(1));

                // Batu pijakan / rumah.
                for (int n = 1; n <= TOTAL_LEVELS; n++) drawNode(g, n, R, unlocked);

                // Steve berdiri di level yang sedang dimainkan.
                Point cur = center(unlocked);
                double u = R / 9.0;
                double sx = cur.x - 4 * u - (unlocked == TOTAL_LEVELS ? R * 1.7 : 0);
                double sy = (unlocked == TOTAL_LEVELS ? cur.y + R * 0.6 : cur.y - R * 0.55) - 12 * u
                        - (pulse ? 2 : 0);
                g.setColor(new Color(0, 0, 0, 55));
                g.fill(new Ellipse2D.Double(sx - u, sy + 12 * u - u, 10 * u, 2.5 * u));
                sprite(g, STEVE, STEVE_PAL, sx, sy, u);

                // Papan "START" di bawah level 1.
                Point s1 = center(1);
                int sy1 = s1.y + (int) (R * 1.15);
                g.setColor(new Color(105, 72, 40));
                g.fillRect(s1.x - 2, sy1 + 14, 4, 14);
                g.setColor(new Color(205, 165, 100));
                g.fillRect(s1.x - 27, sy1, 54, 17);
                g.setColor(WOOD_DARK);
                g.setStroke(new BasicStroke(2));
                g.drawRect(s1.x - 27, sy1, 54, 17);
                g.setStroke(new BasicStroke(1));
                g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 11));
                FontMetrics sfm = g.getFontMetrics();
                g.setColor(new Color(60, 40, 20));
                g.drawString("START", s1.x - sfm.stringWidth("START") / 2, sy1 + 13);

                // Obor di kiri-kanan rumah.
                Point hc = center(TOTAL_LEVELS);
                double tu = R / 14.0;
                for (int side = -1; side <= 1; side += 2) {
                    int tx = hc.x + side * (int) (R * 1.5), ty = hc.y + (int) (R * 0.3);
                    g.setColor(new Color(110, 75, 40));
                    g.fillRect(tx - 2, ty, 4, (int) (R * 0.7));
                    sprite(g, (pulse ^ (side > 0)) ? FIRE_FLIP : FIRE, FIRE_PAL, tx - 4 * tu, ty - 8 * tu, tu);
                }

                // Kupu-kupu beterbangan.
                Color[] wing = {new Color(255, 170, 40), new Color(250, 120, 200), new Color(120, 190, 255)};
                double t = tick * 0.25;
                for (int i = 0; i < 6; i++) {
                    double bx = w * (0.10 + 0.17 * i) + Math.cos(t + i * 2.1) * 26;
                    double by = h * (0.18 + 0.14 * ((i * 3) % 5)) + Math.sin(t * 1.3 + i) * 14;
                    double ww = ((tick + i) % 2 == 0) ? 5 : 2.5;
                    g.setColor(wing[i % 3]);
                    g.fill(new Ellipse2D.Double(bx - ww - 1, by - 3, ww, 6));
                    g.fill(new Ellipse2D.Double(bx + 1, by - 3, ww, 6));
                    g.setColor(new Color(40, 30, 20));
                    g.fillRect((int) bx - 1, (int) by - 3, 2, 7);
                }
                g.dispose();
            }

            private void drawNode(Graphics2D g, int n, int R, int unlocked) {
                Point c = center(n);
                boolean locked = n > unlocked, done = n < unlocked, current = n == unlocked;
                boolean isHouse = n == TOTAL_LEVELS;

                if (hover == n && !locked) {
                    g.setColor(new Color(255, 255, 255, 170));
                    g.fill(new Ellipse2D.Double(c.x - R - 7, c.y - R - 7, 2 * R + 14, 2 * R + 14));
                }
                if (current) {
                    double d = R * (pulse ? 1.45 : 1.3);
                    g.setColor(new Color(190, 255, 60, 110));
                    g.fill(new Ellipse2D.Double(c.x - d, c.y - d, 2 * d, 2 * d));
                }

                if (isHouse) {
                    double hu = R * 2.2 / 10;
                    double hx = c.x - 5 * hu, hy = c.y - 4 * hu;
                    sprite(g, HOUSE, HOUSE_PAL, hx, hy, hu);
                    if (locked) {
                        g.setColor(new Color(128, 128, 128, 130));
                        g.fillRect((int) hx, (int) hy, (int) (10 * hu), (int) (8 * hu));
                    }
                    g.setFont(PIXEL);
                    FontMetrics fm = g.getFontMetrics();
                    g.setColor(new Color(255, 255, 255));
                    String t = String.valueOf(n);
                    g.drawString(t, c.x - fm.stringWidth(t) / 2, (int) (hy + 8 * hu) + 16);
                    return;
                }

                // Batu bulat.
                g.setColor(new Color(0, 0, 0, 60));
                g.fill(new Ellipse2D.Double(c.x - R, c.y - R + R * 0.25, 2 * R, 2 * R));
                Color body = locked ? new Color(150, 150, 150)
                        : done ? new Color(80, 130, 200) : new Color(110, 170, 60);
                g.setColor(body);
                g.fill(new Ellipse2D.Double(c.x - R, c.y - R, 2 * R, 2 * R));
                g.setColor(shade(body, 5, 8));
                g.fill(new Ellipse2D.Double(c.x - R * 0.7, c.y - R * 0.8, R * 0.9, R * 0.6));
                g.setColor(WOOD_DARK);
                g.setStroke(new BasicStroke(3));
                g.draw(new Ellipse2D.Double(c.x - R, c.y - R, 2 * R, 2 * R));
                g.setStroke(new BasicStroke(1));

                if (locked) {
                    // Gembok.
                    g.setColor(new Color(70, 70, 70));
                    g.setStroke(new BasicStroke(3));
                    g.drawArc((int) (c.x - R * 0.25), (int) (c.y - R * 0.55), (int) (R * 0.5), (int) (R * 0.7), 0, 180);
                    g.setStroke(new BasicStroke(1));
                    g.fillRoundRect((int) (c.x - R * 0.38), (int) (c.y - R * 0.1), (int) (R * 0.76), (int) (R * 0.56), 4, 4);
                    g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
                    FontMetrics fm = g.getFontMetrics();
                    g.setColor(new Color(60, 40, 20));
                    String t = String.valueOf(n);
                    g.drawString(t, c.x - fm.stringWidth(t) / 2, c.y + R + 16);
                } else {
                    g.setFont(new Font(Font.MONOSPACED, Font.BOLD, Math.max(14, (int) (R * 0.8))));
                    FontMetrics fm = g.getFontMetrics();
                    String t = String.valueOf(n);
                    g.setColor(new Color(0, 0, 0, 90));
                    g.drawString(t, c.x - fm.stringWidth(t) / 2 + 1, c.y + fm.getAscent() / 2 - 1);
                    g.setColor(Color.WHITE);
                    g.drawString(t, c.x - fm.stringWidth(t) / 2, c.y + fm.getAscent() / 2 - 2);
                }
                if (done) star(g, c.x + R * 0.7, c.y - R * 0.7, R * 0.38, true);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Maze Escape | ES234317");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            CardLayout cards = new CardLayout();
            JPanel root = new JPanel(cards);
            MazeApp app = new MazeApp(new GameState(DEMO, new BfsFinder()));
            Home home = new Home(app);
            Intro intro = new Intro(app);
            root.add(intro, "intro");
            root.add(home, "home");
            root.add(app, "game");

            intro.setOnStart(() -> {
                home.refresh();
                cards.show(root, "home");
                frame.pack();
            });
            home.setOnPlay(n -> {
                app.startLevel(n);
                cards.show(root, "game");
                frame.pack();
            });
            app.setOnHome(() -> {
                home.refresh();
                cards.show(root, "home");
                frame.pack();
            });

            frame.add(root);
            cards.show(root, "intro");   // mulai dari layar pembuka
            frame.pack();
            frame.setLocationByPlatform(true);
            frame.setVisible(true);
            app.playSound("intro");   // jingle sambutan saat layar pembuka tampil
        });
    }
}