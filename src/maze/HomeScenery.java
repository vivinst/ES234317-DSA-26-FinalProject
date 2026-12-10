/**
 * ES234317-Algorithm and Data Structures
 * Semester Ganjil, 2026/2027
 * Group Capstone Project
 * Group #8 (ARVIN)
 * 1 - 5026251010 - Vivin Setyowati (vivinst)
 * 2 - 5026251042 - Meyka Arin Naya Hanifah (meykaarin042)
 */


package maze;

import java.awt.*;
import java.util.Map;

/**
 * Scenery of the level map. The whole map shows ONE world: the world of the highest unlocked level.
 * It changes from Grassland to Ocean, Desert, Snow and Nether as new worlds are unlocked. Every world
 * has its own plants and animal "friends".
 */
final class HomeScenery {
    private static final int CELL = 12;
    private static final int GRASSLAND = 0, OCEAN = 1, DESERT = 2, SNOW = 3, NETHER = 4;
    private static final int LAND = 0, WATER = 1, SAND = 2, LAVA = 3;

    // ---- sprites ----
    private static final String[] TREE = {"..LLL..", ".LLGLL.", "LLGLLGL", "LGLLLGL", ".LLGLL.", "...B...", "...B..."};
    private static final Map<Character, Color> TREE_PAL = Map.of(
        'L', new Color(70, 155, 50), 'G', new Color(44, 118, 36), 'B', new Color(105, 72, 40));
    private static final String[] BUSH = {".LLLLL.", "LLRLLLL", "LLLLLRL", "GGGGGGG"};
    private static final Map<Character, Color> BUSH_PAL = Map.of(
        'L', new Color(60, 145, 45), 'G', new Color(40, 105, 32), 'R', new Color(215, 45, 55));
    private static final String[] MUSHROOM = {".RRR.", "RWRRR", "RRRWR", "..S..", "..S.."};
    private static final Map<Character, Color> MUSHROOM_PAL = Map.of(
        'R', new Color(210, 50, 40), 'W', Color.WHITE, 'S', new Color(232, 222, 200));
    private static final String[] PUMPKIN = {"..S...", ".OOOO.", "OOOOOO", "OOOOOO", ".OOOO."};
    private static final Map<Character, Color> PUMPKIN_PAL = Map.of('O', new Color(228, 128, 30), 'S', new Color(50, 100, 25));
    private static final String[] TUFT = {"..G..", "G.G.G", "GGGGG"};
    private static final Map<Character, Color> TUFT_PAL = Map.of('G', new Color(48, 128, 38));
    private static final String[] FLOWER = {".PPP.", "PPYPP", ".PPP.", "..G..", ".GG..", "..G.."};
    private static final Color STEM = new Color(46, 120, 30);
    private static final Map<Character, Color>[] FLOWER_PALS = pals(
        Map.of('P', new Color(220, 40, 40), 'Y', new Color(255, 220, 60), 'G', STEM),
        Map.of('P', new Color(255, 215, 40), 'Y', new Color(230, 130, 20), 'G', STEM),
        Map.of('P', new Color(70, 110, 230), 'Y', new Color(255, 255, 255), 'G', STEM));
    private static final String[] SHEEP = {"..WWWW...", ".WWWWWWSS", "WWWWWWWSK", "WWWWWWWSS", ".WWWWWW..", "..L..L..."};
    private static final String[] SHEEP_FLIP = flip(SHEEP);
    private static final Map<Character, Color> SHEEP_PAL = Map.of(
        'W', new Color(240, 240, 240), 'S', new Color(200, 170, 140), 'K', new Color(40, 40, 40), 'L', new Color(90, 90, 90));
    private static final Map<Character, Color> BEAR_PAL = Map.of(
        'W', new Color(246, 249, 253), 'S', new Color(225, 232, 240), 'K', new Color(30, 30, 40), 'L', new Color(205, 212, 224));
    private static final String[] CHICKEN = {"...RR.", "..WWWY", "WWWWW.", "WWWWW.", ".WWW..", "..O.O."};
    private static final String[] CHICKEN_FLIP = flip(CHICKEN);
    private static final Map<Character, Color> CHICKEN_PAL = Map.of(
        'R', new Color(215, 40, 40), 'W', new Color(250, 250, 245), 'Y', new Color(250, 190, 40), 'O', new Color(230, 140, 30));

    private static final String[] CORAL = {"P...P", "P.P.P", "PPPPP", ".PPP.", "..P..", "..P.."};
    private static final Map<Character, Color>[] CORAL_PALS = pals(
        Map.of('P', new Color(240, 100, 150)), Map.of('P', new Color(250, 140, 60)), Map.of('P', new Color(170, 90, 210)));
    private static final String[] LILY = {".GGG.", "GGPGG", ".GGG."};
    private static final Map<Character, Color> LILY_PAL = Map.of('G', new Color(60, 150, 50), 'P', new Color(255, 150, 190));
    private static final String[] FISH = {"..OOO..", "OOOEOOO", "..OOO.."};
    private static final Map<Character, Color> FISH_PAL = Map.of('O', new Color(255, 150, 60), 'E', new Color(30, 30, 30));
    private static final String[] CRAB = {"R.....R", ".RRRRR.", "RRKRKRR", ".R.R.R."};
    private static final Map<Character, Color> CRAB_PAL = Map.of('R', new Color(220, 70, 50), 'K', new Color(20, 20, 20));

    private static final String[] CACTUS = {"..G..", "G.G.G", "GGGGG", "..G..", "..G..", "..G.."};
    private static final Map<Character, Color> CACTUS_PAL = Map.of('G', new Color(52, 130, 52));
    private static final String[] DEADBUSH = {"B.B.B", ".BBB.", "..B..", "..B.."};
    private static final Map<Character, Color> DEADBUSH_PAL = Map.of('B', new Color(140, 98, 50));
    private static final String[] ROCK = {".GGG.", "GGGGG", "GGGGG"};
    private static final Map<Character, Color> ROCK_PAL = Map.of('G', new Color(150, 130, 105));
    private static final Map<Character, Color> BASALT_PAL = Map.of('G', new Color(52, 46, 60));
    private static final String[] CAMEL = {"..C.C....", ".CCCCC.N.", "CCCCCCCNN", "CCCCCCCN.", ".L.L.L.L.", ".L.L.L.L."};
    private static final String[] CAMEL_FLIP = flip(CAMEL);
    private static final Map<Character, Color> CAMEL_PAL = Map.of(
        'C', new Color(210, 165, 95), 'N', new Color(190, 140, 75), 'L', new Color(170, 125, 65));

    private static final String[] SPRUCE = {"..W..", ".WGW.", ".GGG.", "WGGGW", "GGGGG", "..B.."};
    private static final Map<Character, Color> SPRUCE_PAL = Map.of(
        'W', new Color(245, 250, 255), 'G', new Color(36, 100, 60), 'B', new Color(95, 65, 35));
    private static final String[] SNOWMAN = {".OOO.", "OKOKO", ".OOO.", ".WWW.", "WWWWW", "WWWWW", ".WWW."};
    private static final Map<Character, Color> SNOWMAN_PAL = Map.of(
        'O', new Color(228, 128, 30), 'K', new Color(40, 30, 10), 'W', new Color(245, 250, 255));

    private static final String[] FUNGUS = {".RRR.", "RRYRR", ".RRR.", "..S..", "..S..", "..S.."};
    private static final Map<Character, Color>[] FUNGUS_PALS = pals(
        Map.of('R', new Color(190, 40, 50), 'Y', new Color(255, 200, 80), 'S', new Color(110, 50, 50)),
        Map.of('R', new Color(30, 150, 150), 'Y', new Color(120, 255, 220), 'S', new Color(30, 90, 100)));
    private static final String[] FIRE = {"....R...", "...RO..R", "..ROO.RO", ".RROORRO", ".ROYYOOR", "RROYYYOR", "ROOYYYOR", ".ROOOOR."};
    private static final String[] FIRE_FLIP = flip(FIRE);
    private static final Map<Character, Color> FIRE_PAL = Map.of(
        'R', new Color(210, 50, 20), 'O', new Color(255, 140, 20), 'Y', new Color(255, 225, 70));
    private static final String[] MAGMA = {"RRRRRR", "RYRRYR", "RRRRRR", "ROOOOR", "R.RR.R"};
    private static final Map<Character, Color> MAGMA_PAL = Map.of(
        'R', new Color(150, 30, 20), 'Y', new Color(255, 220, 60), 'O', new Color(240, 110, 20));
    private static final String[] GHAST = {
        "WWWWWWWWW", "WWWWWWWWW", "WKKWWWKKW", "WWWWWWWWW", "WWWWWWWWW", "WWWKKKWWW", "WWWWWWWWW", "W.W.W.W.W", "W.W.W.W.W"};
    private static final Map<Character, Color> GHAST_PAL = Map.of('W', new Color(242, 242, 242), 'K', new Color(90, 90, 100));

    private HomeScenery() { }

    @SafeVarargs
    private static Map<Character, Color>[] pals(Map<Character, Color>... p) { return p; }

    private static String[] flip(String[] rows) {
        String[] out = new String[rows.length];
        for (int i = 0; i < rows.length; i++) out[i] = new StringBuilder(rows[i]).reverse().toString();
        return out;
    }

    private static int noise(int r, int c, int i, int j) {
        int h = r * 73856093 ^ c * 19349663 ^ i * 83492791 ^ j * 374761393;
        h ^= h >>> 13;
        h *= 1274126177;
        return (h >>> 11) & 7;
    }

    private static Color shade(Color base, int k, int amount) {
        int d = (k - 3) * amount;
        return new Color(Math.max(0, Math.min(255, base.getRed() + d)),
                Math.max(0, Math.min(255, base.getGreen() + d)), Math.max(0, Math.min(255, base.getBlue() + d)));
    }

    private static void spr(Graphics2D g, String[] rows, Map<Character, Color> pal, double x, double y, double u) {
        for (int j = 0; j < rows.length; j++) {
            for (int i = 0; i < rows[j].length(); i++) {
                Color c = pal.get(rows[j].charAt(i));
                if (c == null) continue;
                int x0 = (int) Math.round(x + i * u), x1 = (int) Math.round(x + (i + 1) * u);
                int y0 = (int) Math.round(y + j * u), y1 = (int) Math.round(y + (j + 1) * u);
                g.setColor(c);
                g.fillRect(x0, y0, Math.max(1, x1 - x0), Math.max(1, y1 - y0));
            }
        }
    }

    /** World (0..4) of a level: three levels per world, same order as the maze themes. */
    static int worldOf(int level) { return ((level - 1) / 3) % 5; }

    private static int kind(int world, int r, int c) {
        if (world == OCEAN) return noise(r / 3, c / 3, 4, 4) < 2 ? SAND : WATER;
        if (world == NETHER) return noise(r / 3, c / 3, 5, 5) == 0 ? LAVA : LAND;
        return LAND;
    }

    private static Color ground(int world, int kind, int r, int c, int tick) {
        int k = noise(r, c, 0, 0);
        switch (world) {
            case OCEAN:
                if (kind == SAND) return shade(new Color(228, 222, 178), k, 3);
                Color water = shade(new Color(58, 122, 210), k, 5);
                return (k + tick / 2) % 9 == 0
                        ? new Color(Math.min(255, water.getRed() + 40), Math.min(255, water.getGreen() + 40), Math.min(255, water.getBlue() + 25))
                        : water;
            case DESERT:
                return shade(new Color(232, 196, 118), k, 5);
            case SNOW:
                return noise(r / 2, c / 2, 6, 6) == 0 ? shade(new Color(176, 218, 245), k, 3) : shade(new Color(240, 246, 252), k, 2);
            case NETHER:
                if (kind == LAVA) return ((k + tick) % 6 < 3) ? new Color(255, 150, 30) : new Color(230, 90, 15);
                return shade(new Color(138, 50, 52), k, 7);
            case GRASSLAND:
            default:
                return shade(new Color(104, 172, 52), k, 5);
        }
    }

    private static boolean nearPath(Point[] nodes, double x, double y, double limit) {
        for (int n = 0; n + 1 < nodes.length; n++) {
            Point a = nodes[n], b = nodes[n + 1];
            double dx = b.x - a.x, dy = b.y - a.y;
            double t = ((x - a.x) * dx + (y - a.y) * dy) / (dx * dx + dy * dy);
            t = Math.max(0, Math.min(1, t));
            if (Math.hypot(x - (a.x + t * dx), y - (a.y + t * dy)) < limit) return true;
        }
        return false;
    }

    /** Paints one world over the whole map. The path and the level stones are drawn afterwards. */
    static void paint(Graphics2D g, int w, int h, int R, Point[] nodes, int world, boolean pulse, int tick) {
        for (int r = 0; r * CELL < h; r++) {
            for (int c = 0; c * CELL < w; c++) {
                g.setColor(ground(world, kind(world, r, c), r, c, tick));
                g.fillRect(c * CELL, r * CELL, CELL, CELL);
            }
        }

        double U = R / 10.0;
        int cs = 30;
        for (int gy = 0; gy * cs < h - 34; gy++) {
            for (int gx = 0; gx * cs < w; gx++) {
                int n = noise(gy, gx, 2, 3), m = noise(gy, gx, 6, 2);
                if (n > 5 && m != 0) continue;
                int x = gx * cs + cs / 2 + (noise(gy, gx, 5, 1) - 3) * 4;
                int y = gy * cs + cs / 2 + (noise(gy, gx, 1, 5) - 3) * 4;
                if (x < 16 || x > w - 16) continue;
                if (nearPath(nodes, x, y, n == 0 ? R * 2.4 : R * 1.6)) continue;
                int kind = kind(world, y / CELL, x / CELL);
                boolean right = (noise(gy, gx, 3, 3) & 1) == 0;
                decor(g, world, kind, n, m, x, y, U, right, pulse ? U : 0, tick);
            }
        }

        // Weather: snowflakes in the snow world, embers in the Nether.
        for (int i = 0; i < 70; i++) {
            if (world == SNOW) {
                int fx = (i * 53 + (int) (Math.sin(tick * 0.1 + i) * 8) + w) % w;
                int fy = (i * 97 + tick * 3) % h;
                g.setColor(new Color(255, 255, 255, 230));
                g.fillRect(fx, fy, 3, 3);
            } else if (world == NETHER) {
                int ex = (i * 71 + (int) (Math.sin(tick * 0.15 + i) * 6) + w) % w;
                int ey = h - ((i * 89 + tick * 3) % h);
                g.setColor(new Color(255, 160, 50, 210));
                g.fillRect(ex, ey, 3, 3);
            }
        }
    }

    private static void decor(Graphics2D g, int world, int kind, int n, int m, int x, int y,
                              double U, boolean right, double bob, int tick) {
        switch (world) {
            case OCEAN -> {
                if (kind == WATER) {
                    if (n <= 2) spr(g, LILY, LILY_PAL, x - 2.5 * U, y - 1.5 * U, U);
                    else if (n == 3 || n >= 6) spr(g, FISH, FISH_PAL, x - 3.5 * U, y - 1.5 * U - bob * 2, U * 0.9);
                } else {
                    if (n <= 1) spr(g, CORAL, CORAL_PALS[m % 3], x - 2.5 * U, y - 3 * U, U * 1.1);
                    else if (n <= 3 || n >= 6) spr(g, CRAB, CRAB_PAL, x - 3.5 * U + (pulse(tick) ? U : 0), y - 2 * U, U);
                }
            }
            case DESERT -> {
                if (n <= 1) spr(g, CACTUS, CACTUS_PAL, x - 2.5 * U, y - 3 * U, U * 1.2);
                else if (n == 2) spr(g, DEADBUSH, DEADBUSH_PAL, x - 2.5 * U, y - 2 * U, U);
                else if (n == 3) spr(g, ROCK, ROCK_PAL, x - 2.5 * U, y - 1.5 * U, U);
                else if (n >= 6) spr(g, right ? CAMEL : CAMEL_FLIP, CAMEL_PAL, x - 4.5 * U, y - 3 * U - bob, U);
            }
            case SNOW -> {
                if (n <= 1) spr(g, SPRUCE, SPRUCE_PAL, x - 2.5 * U * 1.4, y - 5 * U * 1.4, U * 1.4);
                else if (n == 3) spr(g, SNOWMAN, SNOWMAN_PAL, x - 2.5 * U * 1.1, y - 6 * U * 1.1 - bob * 0.5, U * 1.1);
                else if (n >= 6) spr(g, right ? SHEEP : SHEEP_FLIP, BEAR_PAL, x - 4.5 * U, y - 3 * U - bob, U);
            }
            case NETHER -> {
                if (kind == LAVA) return;
                if (n <= 1) spr(g, FUNGUS, FUNGUS_PALS[m % 2], x - 2.5 * U, y - 3 * U, U * 1.1);
                else if (n == 2) spr(g, pulse(tick) ? FIRE_FLIP : FIRE, FIRE_PAL, x - 4 * U * 0.9, y - 6 * U * 0.9, U * 0.9);
                else if (n == 3) spr(g, ROCK, BASALT_PAL, x - 2.5 * U, y - 1.5 * U, U);
                else if (n == 6) spr(g, MAGMA, MAGMA_PAL, x - 3 * U, y - 2.5 * U - bob * 2, U);
                else if (n == 7) spr(g, GHAST, GHAST_PAL, x - 4.5 * U, y - 12 * U - bob, U * 0.9);
            }
            default -> {
                switch (n) {
                    case 0 -> spr(g, TREE, TREE_PAL, x - 3.5 * U * 1.6, y - 6 * U * 1.6, U * 1.6);
                    case 1, 2 -> spr(g, FLOWER, FLOWER_PALS[m % 3], x - 2.5 * U, y - 3 * U, U);
                    case 3 -> spr(g, BUSH, BUSH_PAL, x - 3.5 * U * 1.1, y - 2 * U * 1.1, U * 1.1);
                    case 4 -> {
                        if (m < 4) spr(g, MUSHROOM, MUSHROOM_PAL, x - 2.5 * U, y - 2.5 * U, U);
                        else spr(g, PUMPKIN, PUMPKIN_PAL, x - 3 * U, y - 2.5 * U, U);
                    }
                    case 5 -> spr(g, TUFT, TUFT_PAL, x - 2.5 * U, y - 1.5 * U, U);
                    case 6 -> spr(g, right ? SHEEP : SHEEP_FLIP, SHEEP_PAL, x - 4.5 * U * 0.9, y - 3 * U * 0.9 - bob, U * 0.9);
                    default -> spr(g, right ? CHICKEN : CHICKEN_FLIP, CHICKEN_PAL, x - 3 * U * 0.9, y - 3 * U * 0.9 - bob, U * 0.9);
                }
            }
        }
    }

    private static boolean pulse(int tick) { return (tick / 2) % 2 == 0; }
}