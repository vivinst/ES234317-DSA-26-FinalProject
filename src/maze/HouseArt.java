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
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

/** Steve's house, drawn with a door that can be locked (padlock) or swing open. Used by the map, the intro and the finale. */
final class HouseArt {
    private static final String[] ROWS = {
        "....RR....",
        "..RRRRRR..",
        ".RRRRRRRR.",
        "RRRRRRRRRR",
        ".WWWWWWWW.",
        ".WLWDDWLW.",
        ".WWWDDWWW.",
        ".SSSDDSSS."
    };
    // 'D' (the door) is left out on purpose: the door is drawn separately so it can open.

    /** Flower colours shared with the finale. */
    static final Color[] PETALS = {
        new Color(235, 60, 70), new Color(255, 215, 40), new Color(245, 110, 175),
        new Color(90, 130, 240), new Color(255, 150, 40), new Color(255, 255, 255)
    };

    private HouseArt() { }

    private static Color tone(char ch, int i, int j) {
        switch (ch) {
            case 'R':
                if (j == 3) return new Color(122, 40, 38);                       // roof edge
                return ((i + j) % 2 == 0) ? new Color(184, 64, 54) : new Color(164, 52, 46);   // tiles
            case 'W':
                return (j % 2 == 0) ? new Color(222, 186, 122) : new Color(210, 172, 108);     // planks
            case 'L':
                return new Color(150, 200, 230);
            case 'S':
                return ((i + j) % 2 == 0) ? new Color(142, 142, 148) : new Color(118, 118, 124); // cobblestone
            default:
                return null;
        }
    }

    /** Same as before: house without a garden. */
    static void draw(Graphics2D g, double x, double y, double u, boolean locked, double lockOpen, double doorOpen) {
        draw(g, x, y, u, locked, lockOpen, doorOpen, 0);
    }

    /**
     * Draws the house with its top-left corner at (x, y); u is the size of one "pixel".
     * @param locked   true = a padlock hangs on the door
     * @param lockOpen 0 = padlock shut, 1 = padlock fully open (only matters while locked)
     * @param doorOpen 0 = door closed, 1 = door wide open (warm light shines out)
     * @param garden   0 = no flowers, 1 = flowers and bushes in full bloom around the house
     */
    static void draw(Graphics2D g, double x, double y, double u, boolean locked, double lockOpen,
                     double doorOpen, double garden) {
        // Chimney (behind the roof).
        g.setColor(new Color(150, 72, 56));
        g.fill(new Rectangle2D.Double(x + 7 * u, y - 1.1 * u, u, 3 * u));
        g.setColor(new Color(118, 52, 42));
        g.fill(new Rectangle2D.Double(x + 7 * u, y - 0.45 * u, u, 0.1 * u));
        g.fill(new Rectangle2D.Double(x + 7 * u, y + 0.15 * u, u, 0.1 * u));
        g.setColor(new Color(96, 96, 104));
        g.fill(new Rectangle2D.Double(x + 6.85 * u, y - 1.35 * u, 1.3 * u, 0.3 * u));

        // Walls, roof and foundation.
        for (int j = 0; j < ROWS.length; j++) {
            for (int i = 0; i < ROWS[j].length(); i++) {
                Color c = tone(ROWS[j].charAt(i), i, j);
                if (c == null) continue;
                g.setColor(c);
                g.fillRect((int) Math.round(x + i * u), (int) Math.round(y + j * u),
                        (int) Math.ceil(u), (int) Math.ceil(u));
            }
        }
        // Roof ridge highlight.
        g.setColor(new Color(214, 96, 80));
        g.fill(new Rectangle2D.Double(x + 4 * u, y, 2 * u, 0.22 * u));

        // Windows: shutters, frame, glass, cross bars and a flower box.
        for (int wc : new int[]{2, 7}) {
            double wx = x + wc * u, wy = y + 5 * u;
            g.setColor(new Color(74, 140, 84));
            g.fill(new Rectangle2D.Double(wx - 0.5 * u, wy - 0.1 * u, 0.32 * u, 1.2 * u));
            g.fill(new Rectangle2D.Double(wx + 1.18 * u, wy - 0.1 * u, 0.32 * u, 1.2 * u));
            g.setColor(new Color(250, 244, 228));
            g.fill(new Rectangle2D.Double(wx - 0.12 * u, wy - 0.12 * u, 1.24 * u, 1.24 * u));
            g.setPaint(new GradientPaint(0, (float) wy, new Color(175, 220, 245),
                    0, (float) (wy + u), new Color(120, 175, 215)));
            g.fill(new Rectangle2D.Double(wx, wy, u, u));
            g.setColor(new Color(250, 244, 228));
            g.fill(new Rectangle2D.Double(wx + u * 0.46, wy, u * 0.08, u));
            g.fill(new Rectangle2D.Double(wx, wy + u * 0.46, u, u * 0.08));
            g.setColor(new Color(120, 78, 40));
            g.fill(new Rectangle2D.Double(wx - 0.2 * u, wy + 1.05 * u, 1.4 * u, 0.35 * u));
            flower(g, wx + 0.15 * u, wy + 1.05 * u, u * 0.6, 0.9, PETALS[0]);
            flower(g, wx + 0.5 * u, wy + 1.05 * u, u * 0.6, 1.1, PETALS[1]);
            flower(g, wx + 0.85 * u, wy + 1.05 * u, u * 0.6, 0.9, PETALS[2]);
        }

        // The doorway: columns 4-5, rows 5-7.
        double dx = x + 4 * u, dy = y + 5 * u, dw = 2 * u, dh = 3 * u;
        g.setColor(new Color(244, 234, 205));                         // door frame
        g.fill(new Rectangle2D.Double(dx - 0.18 * u, dy - 0.18 * u, dw + 0.36 * u, dh + 0.18 * u));
        if (doorOpen > 0) {
            g.setPaint(new GradientPaint(0, (float) dy, new Color(255, 238, 170), 0, (float) (dy + dh), new Color(205, 140, 60)));
            g.fill(new Rectangle2D.Double(dx, dy, dw, dh));
            g.setPaint(null);
            // Light spilling out in front of the open door.
            g.setColor(new Color(255, 232, 140, (int) (70 * doorOpen)));
            g.fillPolygon(new int[]{(int) dx, (int) (dx + dw), (int) (dx + dw + u * 1.6), (int) (dx - u * 1.6)},
                    new int[]{(int) (dy + dh), (int) (dy + dh), (int) (dy + dh + u * 2.2), (int) (dy + dh + u * 2.2)}, 4);
        }
        double leaf = dw * (1 - 0.88 * doorOpen);   // the door leaf folds toward its hinge on the left
        g.setColor(new Color(85, 55, 30));
        g.fill(new Rectangle2D.Double(dx, dy, leaf, dh));
        g.setColor(new Color(120, 80, 45));
        g.fill(new Rectangle2D.Double(dx + leaf * 0.12, dy + dh * 0.1, leaf * 0.76, dh * 0.8));
        g.setColor(new Color(98, 64, 36));                             // door panels
        g.fill(new Rectangle2D.Double(dx + leaf * 0.2, dy + dh * 0.17, leaf * 0.6, dh * 0.28));
        g.fill(new Rectangle2D.Double(dx + leaf * 0.2, dy + dh * 0.52, leaf * 0.6, dh * 0.3));
        if (doorOpen < 0.5) {
            g.setColor(new Color(230, 200, 60));
            g.fill(new Ellipse2D.Double(dx + leaf - u * 0.38, dy + dh * 0.52, u * 0.2, u * 0.2));
        }

        // Doorstep and two lanterns beside the door.
        g.setColor(new Color(150, 150, 156));
        g.fill(new Rectangle2D.Double(dx - 0.35 * u, y + 8 * u - 0.02 * u, dw + 0.7 * u, 0.3 * u));
        g.setColor(new Color(185, 185, 190));
        g.fill(new Rectangle2D.Double(dx - 0.35 * u, y + 8 * u - 0.02 * u, dw + 0.7 * u, 0.08 * u));
        for (double lx : new double[]{x + 3.38 * u, x + 6.38 * u}) {
            double ly = y + 5.3 * u;
            g.setColor(new Color(255, 225, 120, 60));
            g.fill(new Ellipse2D.Double(lx - 0.3 * u, ly - 0.2 * u, 0.84 * u, 0.84 * u));
            g.setColor(new Color(60, 40, 20));
            g.fill(new Rectangle2D.Double(lx - 0.02 * u, ly - 0.06 * u, 0.28 * u, 0.1 * u));
            g.setColor(new Color(255, 214, 90));
            g.fill(new Rectangle2D.Double(lx, ly + 0.04 * u, 0.24 * u, 0.34 * u));
        }

        if (garden > 0) garden(g, x, y, u, garden);
        if (locked) padlock(g, dx + dw / 2, dy + dh * 0.48, u * 1.15, lockOpen);
    }

    /** Bushes, flower pots and a row of flowers along the foot of the house. bloom: 0..1. */
    static void garden(Graphics2D g, double x, double y, double u, double bloom) {
        if (bloom <= 0) return;
        double dx = x + 4 * u, dw = 2 * u, ground = y + 8 * u;

        // Bushes at both corners, with red berries.
        for (int side = 0; side < 2; side++) {
            double bx = side == 0 ? x - 0.2 * u : x + 10.2 * u;
            double s = 0.6 + 0.4 * bloom, bw = 1.7 * u * s, bh = 1.3 * u * s;
            g.setColor(new Color(40, 110, 34));
            g.fill(new Ellipse2D.Double(bx - bw / 2, ground - bh + 0.1 * u, bw, bh));
            g.setColor(new Color(64, 150, 48));
            g.fill(new Ellipse2D.Double(bx - bw * 0.35, ground - bh * 0.95, bw * 0.5, bh * 0.5));
            g.setColor(new Color(220, 50, 60));
            double br = Math.max(1.5, 0.16 * u * bloom);
            for (int k = 0; k < 3; k++) {
                g.fill(new Ellipse2D.Double(bx + (k - 1) * bw * 0.26 - br, ground - bh * (0.35 + 0.15 * (k % 2)) - br, 2 * br, 2 * br));
            }
        }

        // Flower pots beside the door.
        for (int side = 0; side < 2; side++) {
            double px = side == 0 ? dx - 0.55 * u : dx + dw + 0.55 * u;
            g.setColor(new Color(190, 100, 60));
            g.fill(new Rectangle2D.Double(px - 0.25 * u, ground - 0.4 * u, 0.5 * u, 0.4 * u));
            g.setColor(new Color(150, 76, 44));
            g.fill(new Rectangle2D.Double(px - 0.3 * u, ground - 0.4 * u, 0.6 * u, 0.1 * u));
            flower(g, px - 0.1 * u, ground - 0.4 * u, u * 0.7, 1.0 * bloom, PETALS[side == 0 ? 0 : 3]);
            flower(g, px + 0.12 * u, ground - 0.4 * u, u * 0.7, 1.3 * bloom, PETALS[side == 0 ? 1 : 2]);
        }

        // A row of flowers along the wall (a gap is left in front of the door).
        for (int i = 0; i < 14; i++) {
            double bx = x + (-0.6 + i * 0.86) * u;
            if (bx > dx - 0.8 * u && bx < dx + dw + 0.8 * u) continue;
            double by = ground + 0.1 * u * (i % 2);
            flower(g, bx, by, u * 0.85, (0.9 + 0.45 * (i % 3)) * bloom, PETALS[i % PETALS.length]);
        }
    }

    /** One small flower with its base at (bx, by); h is the stem height in units of u. */
    static void flower(Graphics2D g, double bx, double by, double u, double h, Color petal) {
        if (h <= 0.05) return;
        g.setColor(new Color(46, 120, 30));
        g.fill(new Rectangle2D.Double(bx - 0.05 * u, by - h * u, 0.1 * u, h * u));
        g.fill(new Ellipse2D.Double(bx - 0.28 * u, by - h * u * 0.45, 0.28 * u, 0.14 * u));   // a leaf
        double r = Math.max(1.5, 0.3 * u * Math.min(1, h / 0.6));
        g.setColor(petal);
        g.fill(new Ellipse2D.Double(bx - r, by - h * u - r, 2 * r, 2 * r));
        g.setColor(new Color(255, 215, 60));
        g.fill(new Ellipse2D.Double(bx - r * 0.4, by - h * u - r * 0.4, r * 0.8, r * 0.8));
    }

    /** A golden padlock centred on (cx, cy). open: 0 = shut, 1 = shackle lifted and swung aside. */
    static void padlock(Graphics2D g, double cx, double cy, double size, double open) {
        double bw = size, bh = size * 0.8;
        Graphics2D k = (Graphics2D) g.create();
        k.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // Shackle (the U-shaped bar), lifted and tilted when opening.
        k.setStroke(new BasicStroke((float) (size * 0.2), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        k.setColor(new Color(190, 190, 200));
        Graphics2D s = (Graphics2D) k.create();
        s.translate(cx + bw * 0.3 * open, cy - bh * 0.5 - size * 0.38 * open);
        s.rotate(Math.toRadians(25 * open));
        s.draw(new Arc2D.Double(-bw * 0.3, -bh * 0.5, bw * 0.6, bh * 0.9, 0, 180, Arc2D.OPEN));
        s.dispose();
        // Body.
        k.setColor(new Color(60, 40, 10));
        k.fill(new RoundRectangle2D.Double(cx - bw / 2 - 1.5, cy - bh * 0.5 - 1.5, bw + 3, bh + 3, 6, 6));
        k.setColor(new Color(255, 205, 50));
        k.fill(new RoundRectangle2D.Double(cx - bw / 2, cy - bh * 0.5, bw, bh, 5, 5));
        k.setColor(new Color(255, 240, 150));
        k.fill(new RoundRectangle2D.Double(cx - bw / 2 + 2, cy - bh * 0.5 + 2, bw - 4, bh * 0.3, 3, 3));
        // Keyhole.
        k.setColor(new Color(60, 40, 10));
        k.fill(new Ellipse2D.Double(cx - size * 0.1, cy - size * 0.1, size * 0.2, size * 0.2));
        k.fillRect((int) (cx - size * 0.04), (int) cy, Math.max(1, (int) (size * 0.08)), (int) (size * 0.22));
        k.dispose();
    }
}