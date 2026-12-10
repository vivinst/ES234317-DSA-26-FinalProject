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
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.util.List;
import java.util.Map;
import javax.swing.*;

/** "Choose your hero" screen: five characters on cards, click one, then press the big button. */
final class HeroSelect extends JPanel {
    private static final Color WOOD_LIGHT = new Color(240, 222, 170);
    private static final Color WOOD_DARK = new Color(122, 84, 40);
    private static final Color GRASS = new Color(104, 172, 52);
    private static final Color DIRT = new Color(134, 96, 67);

    private final MazeApp app;
    private Runnable onDone = () -> { };
    private final Rectangle[] cards = new Rectangle[Heroes.ALL.size()];
    private final Rectangle okBtn = new Rectangle();
    private int selected = 0, hover = -1, tick, pickedAt = -100;
    private boolean hoverOk, pressedOk;

    HeroSelect(MazeApp app) {
        this.app = app;
        setLayout(null);
        setPreferredSize(new Dimension(784, 560));
        for (int i = 0; i < cards.length; i++) cards[i] = new Rectangle();

        new Timer(60, e -> { tick++; if (isShowing()) repaint(); }).start();

        addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                int h = cardAt(e.getPoint());
                boolean ok = okBtn.contains(e.getPoint());
                if (h != hover || ok != hoverOk) {
                    hover = h;
                    hoverOk = ok;
                    setCursor(h >= 0 || ok ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
                    repaint();
                }
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                int c = cardAt(e.getPoint());
                if (c >= 0) pick(c);
                if (okBtn.contains(e.getPoint())) { pressedOk = true; repaint(); }
            }
            @Override public void mouseReleased(MouseEvent e) {
                boolean fire = pressedOk && okBtn.contains(e.getPoint());
                pressedOk = false;
                repaint();
                if (fire) confirm();
            }
            @Override public void mouseExited(MouseEvent e) { hover = -1; hoverOk = false; pressedOk = false; repaint(); }
        });

        bind("LEFT", () -> pick((selected + cards.length - 1) % cards.length));
        bind("A", () -> pick((selected + cards.length - 1) % cards.length));
        bind("RIGHT", () -> pick((selected + 1) % cards.length));
        bind("D", () -> pick((selected + 1) % cards.length));
        bind("ENTER", this::confirm);
        bind("SPACE", this::confirm);
    }

    private void bind(String key, Runnable r) {
        String name = "hero-" + key;
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), name);
        getActionMap().put(name, new AbstractAction() {
            public void actionPerformed(ActionEvent e) { r.run(); }
        });
    }

    void setOnDone(Runnable r) { onDone = r; }

    /** Call before showing the screen so the card of the current hero is highlighted. */
    void refresh() { selected = Math.max(0, Heroes.ALL.indexOf(Heroes.current)); }

    private int cardAt(Point p) {
        for (int i = 0; i < cards.length; i++) if (cards[i].contains(p)) return i;
        return -1;
    }

    private void pick(int i) {
        selected = i;
        pickedAt = tick;
        Heroes.current = Heroes.ALL.get(i);
        app.playSound("click");
        repaint();
    }

    private void confirm() {
        app.playSound("start");
        onDone.run();
    }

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

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        int groundY = (int) (h * 0.84);

        for (int y = 0; y < groundY; y += 14) {
            float t = Math.min(1f, y / (float) groundY);
            g.setColor(new Color(Math.round(120 + 100 * t), Math.round(190 + 45 * t), 250));
            g.fillRect(0, y, w, 14);
        }
        int cell = 24;
        for (int r = 0; groundY + r * cell < h; r++) {
            for (int c = 0; c * cell < w; c++) {
                int v = ((r * 7 + c * 13) % 5 - 2) * 6;
                Color base = r < 1 ? GRASS : DIRT;
                g.setColor(new Color(clamp(base.getRed() + v), clamp(base.getGreen() + v), clamp(base.getBlue() + v)));
                g.fillRect(c * cell, groundY + r * cell, cell, cell);
            }
        }

        // Title sign.
        int bw = Math.min(w - 80, 560), bh = 84, bx = (w - bw) / 2, by = 22;
        g.setColor(WOOD_LIGHT);
        g.fillRect(bx, by, bw, bh);
        g.setColor(WOOD_DARK);
        g.setStroke(new BasicStroke(5));
        g.drawRect(bx + 2, by + 2, bw - 5, bh - 5);
        g.setStroke(new BasicStroke(1));
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 34));
        FontMetrics fm = g.getFontMetrics();
        String title = "CHOOSE YOUR HERO";
        g.setColor(new Color(200, 170, 110));
        g.drawString(title, (w - fm.stringWidth(title)) / 2 + 3, by + 44 + 3);
        g.setColor(new Color(60, 40, 20));
        g.drawString(title, (w - fm.stringWidth(title)) / 2, by + 44);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
        fm = g.getFontMetrics();
        String sub = "Click a hero, then press the button.";
        g.setColor(new Color(40, 110, 40));
        g.drawString(sub, (w - fm.stringWidth(sub)) / 2, by + 70);

        // Cards.
        List<Heroes.Hero> all = Heroes.ALL;
        int n = all.size(), gap = 12;
        int cw = Math.min(140, (w - 60 - (n - 1) * gap) / n), ch = 220;
        int total = n * cw + (n - 1) * gap, x0 = (w - total) / 2, y0 = by + bh + 26;
        for (int i = 0; i < n; i++) {
            boolean sel = i == selected, hov = i == hover;
            int cx = x0 + i * (cw + gap), cy = y0 - (hov || sel ? 6 : 0);
            cards[i].setBounds(cx, y0 - 6, cw, ch + 6);
            g.setColor(new Color(0, 0, 0, 55));
            g.fillRect(cx + 5, cy + 7, cw, ch);
            g.setColor(sel ? new Color(255, 244, 200) : WOOD_LIGHT);
            g.fillRect(cx, cy, cw, ch);
            g.setColor(sel ? new Color(90, 170, 40) : WOOD_DARK);
            g.setStroke(new BasicStroke(sel ? 6 : 4));
            g.drawRect(cx + 2, cy + 2, cw - 5, ch - 5);
            g.setStroke(new BasicStroke(1));

            Heroes.Hero hero = all.get(i);
            double u = 7;
            double hop = sel ? Math.abs(Math.sin((tick - pickedAt) * 0.35)) * (tick - pickedAt < 12 ? 14 : 3) : 0;
            double sx = cx + (cw - 8 * u) / 2, sy = cy + 24 - hop;
            g.setColor(new Color(0, 0, 0, 55));
            g.fill(new Ellipse2D.Double(sx - u, cy + 24 + 12 * u - u, 10 * u, 2.4 * u));
            sprite(g, hero.sprite(), hero.palette(), sx, sy, u);

            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 18));
            fm = g.getFontMetrics();
            g.setColor(new Color(60, 40, 20));
            g.drawString(hero.name(), cx + (cw - fm.stringWidth(hero.name())) / 2, cy + 148);
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 11));
            fm = g.getFontMetrics();
            g.setColor(new Color(110, 80, 40));
            g.drawString(hero.tagline(), cx + (cw - fm.stringWidth(hero.tagline())) / 2, cy + 168);
            if (sel) {
                String tag = "SELECTED";
                g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
                fm = g.getFontMetrics();
                int tw = fm.stringWidth(tag) + 16;
                g.setColor(new Color(90, 170, 40));
                g.fillRect(cx + (cw - tw) / 2, cy + 180, tw, 22);
                g.setColor(Color.WHITE);
                g.drawString(tag, cx + (cw - fm.stringWidth(tag)) / 2, cy + 196);
            }
        }

        // Confirm button.
        int bwid = 280, bhei = 64;
        int sbx = (w - bwid) / 2, sby = y0 + ch + 28;
        okBtn.setBounds(sbx, sby, bwid, bhei);
        Color base = new Color(110, 170, 60);
        g.setColor(new Color(0, 0, 0, 70));
        g.fillRect(sbx + 5, sby + 7, bwid, bhei);
        g.setColor(pressedOk ? base.darker() : hoverOk ? new Color(135, 195, 80) : base);
        g.fillRect(sbx, sby, bwid, bhei);
        g.setColor(new Color(255, 255, 255, 45));
        g.fillRect(sbx + 4, sby + 4, bwid - 8, bhei / 3);
        g.setColor(WOOD_DARK);
        g.setStroke(new BasicStroke(5));
        g.drawRect(sbx + 2, sby + 2, bwid - 5, bhei - 5);
        g.setStroke(new BasicStroke(1));
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 30));
        fm = g.getFontMetrics();
        String label = "LET'S GO!";
        int tx = sbx + (bwid - fm.stringWidth(label)) / 2;
        int ty = sby + (bhei + fm.getAscent()) / 2 - 4 + (pressedOk ? 2 : 0);
        g.setColor(new Color(40, 70, 20));
        g.drawString(label, tx + 3, ty + 3);
        g.setColor(Color.WHITE);
        g.drawString(label, tx, ty);

        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        fm = g.getFontMetrics();
        String help = "Left / Right (A / D) to switch   |   ENTER to start";
        g.setColor(new Color(255, 255, 255, 220));
        g.drawString(help, (w - fm.stringWidth(help)) / 2, h - 14);
        g.dispose();
    }

    private static int clamp(int v) { return Math.max(0, Math.min(255, v)); }
}