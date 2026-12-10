package maze;

import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Map;

/** Steve's house, drawn with a door that can be locked (padlock) or swing open. Used by the map and the finale. */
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
    // 'D' (the door) is left out here on purpose: the door is drawn separately so it can open.
    private static final Map<Character, Color> PAL = Map.of(
        'R', new Color(130, 80, 40), 'W', new Color(165, 125, 70), 'L', new Color(150, 200, 230),
        'S', new Color(125, 125, 125));

    private HouseArt() { }

    /**
     * Draws the house with its top-left corner at (x, y); u is the size of one "pixel".
     * @param locked   true = a padlock hangs on the door
     * @param lockOpen 0 = padlock shut, 1 = padlock fully open (only matters while locked)
     * @param doorOpen 0 = door closed, 1 = door wide open (warm light shines out)
     */
    static void draw(Graphics2D g, double x, double y, double u, boolean locked, double lockOpen, double doorOpen) {
        for (int j = 0; j < ROWS.length; j++) {
            for (int i = 0; i < ROWS[j].length(); i++) {
                Color c = PAL.get(ROWS[j].charAt(i));
                if (c == null) continue;
                g.setColor(c);
                g.fillRect((int) Math.round(x + i * u), (int) Math.round(y + j * u),
                        (int) Math.ceil(u), (int) Math.ceil(u));
            }
        }
        // The doorway: columns 4-5, rows 5-7.
        double dx = x + 4 * u, dy = y + 5 * u, dw = 2 * u, dh = 3 * u;
        if (doorOpen > 0) {
            g.setPaint(new GradientPaint(0, (float) dy, new Color(255, 238, 170), 0, (float) (dy + dh), new Color(205, 140, 60)));
            g.fill(new java.awt.geom.Rectangle2D.Double(dx, dy, dw, dh));
            g.setPaint(null);
            // Light spilling out in front of the open door.
            g.setColor(new Color(255, 232, 140, (int) (70 * doorOpen)));
            g.fillPolygon(new int[]{(int) dx, (int) (dx + dw), (int) (dx + dw + u * 1.6), (int) (dx - u * 1.6)},
                    new int[]{(int) (dy + dh), (int) (dy + dh), (int) (dy + dh + u * 2.2), (int) (dy + dh + u * 2.2)}, 4);
        }
        double leaf = dw * (1 - 0.88 * doorOpen);   // the door leaf folds toward its hinge on the left
        g.setColor(new Color(85, 55, 30));
        g.fill(new java.awt.geom.Rectangle2D.Double(dx, dy, leaf, dh));
        g.setColor(new Color(120, 80, 45));
        g.fill(new java.awt.geom.Rectangle2D.Double(dx + leaf * 0.12, dy + dh * 0.1, leaf * 0.76, dh * 0.8));
        if (doorOpen < 0.5) {
            g.setColor(new Color(230, 200, 60));
            g.fill(new Ellipse2D.Double(dx + leaf - u * 0.38, dy + dh * 0.52, u * 0.2, u * 0.2));
        }
        if (locked) padlock(g, dx + dw / 2, dy + dh * 0.48, u * 1.15, lockOpen);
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