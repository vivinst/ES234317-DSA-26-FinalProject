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
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * The ending. After the treasure of the last level is opened, the hero walks to the locked house,
 * the golden key flies to the padlock, the padlock opens, the door swings open, the family runs out
 * cheering, flowers bloom around the house and the hero goes home.
 */
final class Finale extends JPanel {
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
    private static final Color[] CONFETTI = {
        new Color(255, 215, 40), new Color(110, 200, 60), new Color(80, 170, 240),
        new Color(245, 100, 150), new Color(255, 150, 40), Color.WHITE};
    private static final Color GRASS = new Color(104, 172, 52);
    private static final Color DIRT = new Color(134, 96, 67);
    private static final Color WOOD_DARK = new Color(122, 84, 40);

    // ---- The family: Dad, Mom, sister, brother ----
    private static final String[] DAD_DOWN = {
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
    private static final String[] MOM_DOWN = {
        "HHHHHHHH",
        "HHHHHHHH",
        "HSSSSSSH",
        "HBWSSWBH",
        "HSSMMSSH",
        "SCCCCCCS",
        "SCCCCCCS",
        "SCCCCCCS",
        ".PPPPPP.",
        ".PP..PP.",
        ".PP..PP.",
        ".GG..GG."
    };
    // Arms up (cheering): the hands are next to the head.
    private static final String[] FAM_UP = {
        "HHHHHHHH",
        "HHHHHHHH",
        "HSSSSSSH",
        "SBWSSWBS",
        "SSSMMSSS",
        ".CCCCCC.",
        ".CCCCCC.",
        ".CCCCCC.",
        ".PPPPPP.",
        ".PP..PP.",
        ".PP..PP.",
        ".GG..GG."
    };
    private static final String[][] FAM_DOWN = {DAD_DOWN, MOM_DOWN, DAD_DOWN, MOM_DOWN};
    private static final double[] FAM_SCALE = {0.95, 0.90, 0.65, 0.58};   // relative to the hero
    private static final List<Map<Character, Color>> FAM_PALS = List.of(
        Map.of('H', new Color(60, 40, 25), 'S', new Color(214, 160, 125), 'W', Color.WHITE,
               'B', new Color(40, 40, 40), 'M', new Color(150, 70, 60), 'C', new Color(60, 110, 200),
               'P', new Color(70, 70, 90), 'G', new Color(60, 50, 40)),
        Map.of('H', new Color(150, 70, 40), 'S', new Color(222, 170, 135), 'W', Color.WHITE,
               'B', new Color(40, 100, 60), 'M', new Color(190, 70, 80), 'C', new Color(235, 110, 155),
               'P', new Color(130, 85, 160), 'G', new Color(90, 60, 50)),
        Map.of('H', new Color(235, 185, 60), 'S', new Color(214, 160, 125), 'W', Color.WHITE,
               'B', new Color(60, 60, 200), 'M', new Color(160, 70, 60), 'C', new Color(90, 180, 90),
               'P', new Color(60, 90, 170), 'G', new Color(80, 60, 40)),
        Map.of('H', new Color(40, 28, 28), 'S', new Color(222, 170, 135), 'W', Color.WHITE,
               'B', new Color(60, 40, 30), 'M', new Color(200, 70, 80), 'C', new Color(250, 200, 60),
               'P', new Color(215, 105, 145), 'G', new Color(110, 70, 50)));

    private static final String[] HEART = {".R.R.", "RRRRR", "RRRRR", ".RRR.", "..R.."};
    private static final Map<Character, Color> HEART_PAL = Map.of('R', new Color(235, 60, 95));

    // Timeline (one frame = 40 ms).
    private static final int WALK_END = 40;       // hero walks up to the house
    private static final int KEY_START = 40;      // golden key flies to the padlock
    private static final int KEY_END = 85;
    private static final int LOCK_OPEN_END = 100; // padlock springs open
    private static final int DOOR_END = 135;      // door swings open
    private static final int FAM_START = 108;     // the family starts coming out of the door
    private static final int FAM_STAGGER = 7;     // frames between family members
    private static final int FAM_WALK = 24;       // frames each member needs to reach its spot
    private static final int ENTER_START = 140;   // hero walks into the house
    private static final int ENTER_END = 195;
    private static final int FANFARE_AT = 150;
    private static final int DONE = 205;          // text and button appear

    private final MazeApp app;
    private final JButton back = new JButton("BACK TO MAP");
    private Runnable onHome = () -> { };
    private final List<double[]> confetti = new ArrayList<>();   // x, y, vx, vy, spin, size, colour
    private final Random rnd = new Random();
    private int f, moves, best, stars;
    private boolean fanfarePlayed;

    Finale(MazeApp app) {
        this.app = app;
        setLayout(null);
        setPreferredSize(new Dimension(784, 560));

        back.setFont(new Font(Font.MONOSPACED, Font.BOLD, 18));
        back.setFocusPainted(false);
        back.setFocusable(false);
        back.setOpaque(true);
        back.setBackground(new Color(110, 170, 60));
        back.setForeground(Color.WHITE);
        back.setBorder(BorderFactory.createCompoundBorder(new LineBorder(WOOD_DARK, 3), new EmptyBorder(6, 14, 6, 14)));
        back.setVisible(false);
        back.addActionListener(e -> { app.playSound("click"); onHome.run(); });
        add(back);

        new Timer(40, e -> { if (isShowing()) step(); }).start();
        // Click anywhere to skip the animation.
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                if (f < DONE) {
                    f = DONE;
                    if (!fanfarePlayed) { fanfarePlayed = true; app.playSound("finale"); }
                    repaint();
                }
            }
        });
    }

    void setOnHome(Runnable r) { onHome = r; }

    /** Starts the ending. The numbers are the result of the last level (shown at the end). */
    void start(int moves, int best, int stars) {
        this.moves = moves;
        this.best = best;
        this.stars = stars;
        f = 0;
        fanfarePlayed = false;
        confetti.clear();
        back.setVisible(false);
        repaint();
    }

    @Override public void doLayout() {
        back.setBounds((getWidth() - 230) / 2, getHeight() - 78, 230, 50);
    }

    private void step() {
        f++;
        if (f == KEY_START) app.playSound("key");
        if (f == KEY_END) app.playSound("click");
        if (f == LOCK_OPEN_END) app.playSound("creak");
        if (f == FAM_START + 2 * FAM_STAGGER + FAM_WALK) app.playSound("win");   // the family arrives and cheers
        if (f == FANFARE_AT && !fanfarePlayed) { fanfarePlayed = true; app.playSound("finale"); }
        if (f >= FANFARE_AT && f < FANFARE_AT + 130) {
            for (int i = 0; i < 3; i++) {
                confetti.add(new double[]{rnd.nextDouble() * getWidth(), -10, rnd.nextDouble() * 2 - 1,
                        1.5 + rnd.nextDouble() * 2, rnd.nextDouble() * 6.28, 5 + rnd.nextInt(5), rnd.nextInt(CONFETTI.length)});
            }
        }
        for (double[] c : confetti) {
            c[0] += c[2] + Math.sin(f * 0.1 + c[4]) * 0.6;
            c[1] += c[3];
            c[4] += 0.15;
        }
        confetti.removeIf(c -> c[1] > getHeight() + 20);
        if (f >= DONE && !back.isVisible()) back.setVisible(true);
        repaint();
    }

    private static double ease(double t) {
        t = Math.max(0, Math.min(1, t));
        return t * t * (3 - 2 * t);
    }

    private static double lerp(double a, double b, double t) { return a + (b - a) * t; }

    private static void sprite(Graphics2D g, String[] rows, Map<Character, Color> pal, double x, double y, double u) {
        for (int j = 0; j < rows.length; j++) {
            for (int i = 0; i < rows[j].length(); i++) {
                Color c = pal.get(rows[j].charAt(i));
                if (c == null) continue;
                g.setColor(c);
                g.fillRect((int) Math.round(x + i * u), (int) Math.round(y + j * u), (int) Math.ceil(u), (int) Math.ceil(u));
            }
        }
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

    private static void shadowText(Graphics2D g, String s, int cx, int y, Color main) {
        FontMetrics fm = g.getFontMetrics();
        int x = cx - fm.stringWidth(s) / 2;
        g.setColor(new Color(0, 0, 0, 120));
        g.drawString(s, x + 2, y + 2);
        g.setColor(main);
        g.drawString(s, x, y);
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        int groundY = (int) (h * 0.80);

        // Sky, sun, clouds.
        for (int y = 0; y < groundY; y += 14) {
            float t = Math.min(1f, y / (float) groundY);
            g.setColor(new Color(Math.round(120 + 100 * t), Math.round(190 + 45 * t), 250));
            g.fillRect(0, y, w, 14);
        }
        int sun = 54, sunX = (int) (w * 0.86), sunY = (int) (h * 0.07);
        g.setColor(new Color(255, 240, 150, 110));
        g.fillRect(sunX - 16, sunY - 16, sun + 32, sun + 32);
        g.setColor(new Color(255, 225, 70));
        g.fillRect(sunX, sunY, sun, sun);
        g.setColor(new Color(255, 255, 255, 235));
        for (int i = 0; i < 3; i++) {
            int cx = (int) ((f * (0.6 + 0.2 * i) + i * w / 3.0) % (w + 160)) - 80, cy = (int) (h * (0.2 + 0.1 * i));
            g.fillRect(cx, cy, 90, 18);
            g.fillRect(cx + 16, cy - 14, 54, 16);
        }
        // Ground.
        int cell = 24;
        for (int r = 0; groundY + r * cell < h; r++) {
            for (int c = 0; c * cell < w; c++) {
                int v = ((r * 7 + c * 13) % 5 - 2) * 6;
                Color base = r < 1 ? GRASS : DIRT;
                g.setColor(new Color(Math.max(0, Math.min(255, base.getRed() + v)),
                        Math.max(0, Math.min(255, base.getGreen() + v)), Math.max(0, Math.min(255, base.getBlue() + v))));
                g.fillRect(c * cell, groundY + r * cell, cell, cell);
            }
        }

        // House.
        double hu = Math.max(8, Math.min(w / 26.0, h / 19.0));
        double hx = w * 0.64 - 5 * hu, hy = groundY - 8 * hu + hu * 0.6;
        double doorCx = hx + 5 * hu, doorCy = hy + 6.5 * hu;
        double lockOpen = ease((f - KEY_END) / (double) (LOCK_OPEN_END - KEY_END));
        double doorOpen = ease((f - LOCK_OPEN_END) / (double) (DOOR_END - LOCK_OPEN_END));
        double bloom = ease((f - LOCK_OPEN_END) / 50.0);          // flowers grow after the padlock opens
        g.setColor(new Color(0, 0, 0, 50));
        g.fill(new Ellipse2D.Double(hx - hu, groundY + hu * 0.1, 12 * hu, hu * 1.4));
        HouseArt.draw(g, hx, hy, hu, f < LOCK_OPEN_END, lockOpen, doorOpen, bloom);

        // Padlock falling off after it opened.
        if (f >= LOCK_OPEN_END && f < LOCK_OPEN_END + 26) {
            double t = (f - LOCK_OPEN_END) * 0.04;
            Graphics2D lg = (Graphics2D) g.create();
            lg.translate(doorCx + t * hu * 2, doorCy + 4.5 * hu * t * t * 6);
            lg.rotate(t * 5);
            HouseArt.padlock(lg, 0, 0, hu * 1.15, 1);
            lg.dispose();
        }

        // Flowers all over the grass (a gap is left where the house garden already grows).
        if (bloom > 0) {
            double fu = hu * 0.5;
            int count = 34;
            for (int i = 0; i < count; i++) {
                double bx = 10 + i * (w - 20) / (double) (count - 1) + ((i * 7) % 5 - 2) * 4;
                if (bx > hx - 0.5 * hu && bx < hx + 10.5 * hu) continue;
                double by = groundY + 7 + (i % 3) * 6;
                HouseArt.flower(g, bx, by, fu, (1.1 + 0.35 * (i % 4)) * bloom, HouseArt.PETALS[(i * 5) % HouseArt.PETALS.length]);
            }
        }

        // Hero.
        Heroes.Hero hero = Heroes.current;
        double su = hu * 0.30;

        // The family comes out of the door, walks in front of the house and cheers.
        if (f >= FAM_START) {
            double feet = groundY + su * 0.6;
            double cursor = doorCx + 1.3 * hu;
            for (int i = 0; i < FAM_SCALE.length; i++) {
                double u = su * FAM_SCALE[i];
                double finalX = cursor;
                cursor += 8 * u + hu * 0.1;
                double t = (f - FAM_START - i * FAM_STAGGER) / (double) FAM_WALK;
                if (t <= 0) continue;
                boolean arrived = t >= 1;
                double x = lerp(doorCx - 4 * u, finalX, ease(t));
                double hop = arrived ? Math.abs(Math.sin(f * 0.35 + i * 1.3)) * u * 2.5
                        : Math.abs(Math.sin(f * 0.55)) * u * 0.7;
                boolean armsUp = arrived && ((f / 4 + i) % 2 == 0);
                float a = (float) Math.min(1, t * 3);

                Graphics2D fg = (Graphics2D) g.create();
                fg.setComposite(AlphaComposite.SrcOver.derive(a));
                fg.setColor(new Color(0, 0, 0, 60));
                fg.fill(new Ellipse2D.Double(x - u, feet - u, 10 * u, 1.8 * u));
                sprite(fg, armsUp ? FAM_UP : FAM_DOWN[i], FAM_PALS.get(i), x, feet - 12 * u - hop, u);
                fg.dispose();

                if (arrived) {   // hearts floating up
                    double ph = ((f + i * 17) % 50) / 50.0;
                    double hxp = x + 4 * u + Math.sin(ph * 6 + i) * u * 1.5;
                    double hyp = feet - 12 * u - hop - ph * hu * 2.2 - u;
                    Graphics2D hg = (Graphics2D) g.create();
                    hg.setComposite(AlphaComposite.SrcOver.derive((float) Math.max(0, 1 - ph)));
                    sprite(hg, HEART, HEART_PAL, hxp, hyp, hu * 0.11);
                    hg.dispose();
                }
            }
        }

        double standX = w * 0.36 - 4 * su;
        double heroX;
        if (f < WALK_END) heroX = lerp(w * 0.08, standX, ease(f / (double) WALK_END));
        else if (f < ENTER_START) heroX = standX;
        else heroX = lerp(standX, doorCx - 4 * su, ease((f - ENTER_START) / (double) (ENTER_END - ENTER_START)));
        boolean walking = f < WALK_END || (f >= ENTER_START && f < ENTER_END);
        double bob = walking ? Math.abs(Math.sin(f * 0.55)) * su * 0.7 : 0;
        double heroY = groundY - 12 * su + su * 0.6 - bob;
        float alpha = f >= ENTER_END - 14 ? (float) Math.max(0, 1 - (f - (ENTER_END - 14)) / 14.0) : 1f;
        if (f >= ENTER_END + 1) alpha = 0f;
        if (alpha > 0) {
            Graphics2D hg = (Graphics2D) g.create();
            hg.setComposite(AlphaComposite.SrcOver.derive(alpha));
            hg.setColor(new Color(0, 0, 0, 60));
            hg.fill(new Ellipse2D.Double(heroX - su, groundY - su * 0.4, 10 * su, su * 1.8));
            sprite(hg, hero.sprite(), hero.palette(), heroX, heroY, su);
            hg.dispose();
        }

        // Golden key flying from the hero to the padlock.
        if (f >= KEY_START && f < LOCK_OPEN_END + 6) {
            double t = ease((f - KEY_START) / (double) (KEY_END - KEY_START));
            double sx = standX + 7 * su, sy = heroY + 4 * su;
            double kx = lerp(sx, doorCx, t), ky = lerp(sy, doorCy, t) - Math.sin(Math.PI * t) * hu * 3.2;
            double uk = hu * 0.2;
            double spin = f < KEY_END ? Math.abs(Math.cos(t * 14)) * 0.8 + 0.2 : 1;
            float a = f < LOCK_OPEN_END ? 1f : (float) Math.max(0, 1 - (f - LOCK_OPEN_END) / 6.0);
            Graphics2D kg = (Graphics2D) g.create();
            kg.setComposite(AlphaComposite.SrcOver.derive(a));
            kg.setColor(new Color(255, 235, 120, 90));
            kg.fill(new Ellipse2D.Double(kx - hu * 0.9, ky - hu * 0.9, hu * 1.8, hu * 1.8));
            AffineTransform old = kg.getTransform();
            kg.translate(kx, ky);
            kg.scale(spin, 1);
            if (f >= KEY_END) kg.rotate(Math.sin((f - KEY_END) * 0.5) * 0.5);
            sprite(kg, KEY, KEY_PAL, -3 * uk, -5.5 * uk, uk);
            kg.setTransform(old);
            kg.dispose();
        }

        // Light and sparkles at the open door.
        if (doorOpen > 0.3) {
            for (int i = 0; i < 8; i++) {
                double t = ((f * 1.2 + i * 17) % 60) / 60.0;
                double sx = doorCx + Math.sin(i * 2.1 + f * 0.05) * hu * 1.6;
                double sy = doorCy + hu * 1.4 - t * hu * 4;
                g.setColor(new Color(255, 245, 160, (int) (230 * (1 - t))));
                int s = Math.max(3, (int) (hu * 0.2));
                g.fillRect((int) sx, (int) sy, s, s);
            }
        }

        // Butterflies around the flower garden.
        if (bloom > 0.5) {
            Color[] wing = {new Color(255, 170, 40), new Color(250, 120, 200), new Color(120, 190, 255), new Color(255, 240, 90)};
            double t = f * 0.25;
            for (int i = 0; i < 5; i++) {
                double bx = hx + hu * (-1.5 + 3.1 * i) + Math.cos(t + i * 2.1) * hu * 1.2;
                double by = groundY - hu * (1.2 + 0.7 * (i % 3)) + Math.sin(t * 1.3 + i) * hu * 0.6;
                double ww = ((f + i) % 2 == 0) ? 5 : 2.5;
                g.setColor(wing[i % wing.length]);
                g.fill(new Ellipse2D.Double(bx - ww - 1, by - 3, ww, 6));
                g.fill(new Ellipse2D.Double(bx + 1, by - 3, ww, 6));
                g.setColor(new Color(40, 30, 20));
                g.fillRect((int) bx - 1, (int) by - 3, 2, 7);
            }
        }

        // Confetti.
        for (double[] c : confetti) {
            Graphics2D cg = (Graphics2D) g.create();
            cg.translate(c[0], c[1]);
            cg.rotate(c[4]);
            cg.setColor(CONFETTI[(int) c[6]]);
            cg.fillRect((int) (-c[5] / 2), (int) (-c[5] / 3), (int) c[5], (int) (c[5] * 0.66));
            cg.dispose();
        }

        // Captions while it plays.
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 24));
        String cap = null;
        if (f < KEY_START) cap = "The house is locked...";
        else if (f < LOCK_OPEN_END) cap = "..." + hero.name() + " found the golden key!";
        else if (f < FAM_START + 10) cap = "Click! The door opens...";
        else if (f < ENTER_START) cap = "Mom, Dad and the kids cheer!";
        else if (f < DONE) cap = "Welcome home, " + hero.name() + "!";
        if (cap != null) shadowText(g, cap, w / 2, (int) (h * 0.14), Color.WHITE);

        // Final screen.
        if (f >= DONE) {
            double a = Math.min(1, (f - DONE) / 10.0);
            g.setColor(new Color(20, 40, 10, (int) (170 * a)));
            g.fillRect(w / 2 - 250, (int) (h * 0.05), 500, 150);
            g.setColor(WOOD_DARK);
            g.setStroke(new BasicStroke(4));
            g.drawRect(w / 2 - 248, (int) (h * 0.05) + 2, 496, 146);
            g.setStroke(new BasicStroke(1));
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 34));
            shadowText(g, "YOU MADE IT HOME!", w / 2, (int) (h * 0.05) + 52, new Color(255, 230, 90));
            for (int i = 0; i < 5; i++) star(g, w / 2.0 + (i - 2) * 38, h * 0.05 + 84, 15, i < stars);
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
            shadowText(g, "Last maze: " + moves + " moves | best " + best, w / 2, (int) (h * 0.05) + 128, Color.WHITE);
        }
        g.dispose();
    }
}