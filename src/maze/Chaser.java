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
import java.awt.geom.Ellipse2D;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/** Monster pemburu: muncul di titik start, lalu mengejar pemain memakai BFS. */
final class Chaser {
    private static final int TICK = 40;          // ms per frame
    private static final int FALL_FRAMES = 28;   // lama animasi mati
    private static final int SPAWN_AFTER_MOVES = 3; // monster muncul setelah 3 langkah pemain

    private static final String[] SPRITE = {
        "H......H", "HH....HH", ".PPPPPP.", "PPPPPPPP", "PRRPPRRP", "PPPPPPPP",
        "PPWKWKPP", ".PPPPPP.", "PPPPPPPP", "P.PPPP.P", "..PP.PP.", ".KK...KK"};
    private static final Map<Character, Color> PAL = Map.of(
        'H', new Color(230, 220, 200), 'P', new Color(75, 30, 100), 'R', new Color(255, 40, 40),
        'W', Color.WHITE, 'K', new Color(25, 10, 35));

    private final Supplier<GameState> game;
    private final Runnable repaint, onCatch, onDead;
    private final Timer timer = new Timer(TICK, e -> tick());

    private Cell pos;                // null = belum muncul
    private boolean enabled, started, dead;
    private int stepMs, waited, frame, fall, playerSteps;

    Chaser(Supplier<GameState> game, Runnable repaint, Runnable onCatch, Runnable onDead) {
        this.game = game;
        this.repaint = repaint;
        this.onCatch = onCatch;
        this.onDead = onDead;
    }

    /** level mulai dari 0. Level pertama aman (tanpa monster). */
    void reset(int level) {
        timer.stop();
        enabled = level > 0;
        stepMs = Math.max(400, 700 - (level - 1) * 40);   // kecepatan sedang, meningkat tiap level
        pos = null;
        started = dead = false;
        waited = frame = fall = playerSteps = 0;
    }

    void stop() { timer.stop(); }
    boolean dead() { return dead; }
    double fall() { return Math.min(1.0, fall / 12.0); }

    /** Panggil setelah pemain melangkah. True kalau pemain menabrak monster. */
    boolean playerMoved() {
        if (!enabled) return false;

        // Beri pemain kesempatan 3 langkah sebelum monster muncul.
        if (!started) {
            playerSteps++;
            if (playerSteps >= SPAWN_AFTER_MOVES) {
                started = true;
                pos = game.get().maze().start();
                waited = 0;
                timer.start();
            }
        }
        return checkCatch();
    }

    private boolean checkCatch() {
        if (dead || pos == null || !pos.equals(game.get().player())) return false;
        dead = true;
        timer.start();
        onCatch.run();
        return true;
    }

    private void tick() {
        frame++;
        GameState g = game.get();
        if (dead) {
            if (++fall >= FALL_FRAMES) { timer.stop(); onDead.run(); }
        } else if (g.won()) {
            timer.stop();
        } else {
            waited += TICK;
            if (pos != null && waited >= stepMs) {
                waited = 0;
                List<Cell> route = new BfsFinder().path(g.maze(), pos, g.player());
                if (route.size() > 1) pos = route.get(1);
                checkCatch();
            }
        }
        repaint.run();
    }

    void draw(Graphics2D g, int ox, int oy, int T) {
        if (!enabled || !started) return;
        Maze m = game.get().maze();
        if (pos == null) return;
        double u = T / 12.0;
        // Saat menangkap, monster bergeser ke samping supaya korbannya terlihat.
        double x = ox + pos.col() * T + (T - 8 * u) / 2 + (dead ? T * 0.4 : 0);
        double y = oy + pos.row() * T - (frame / 6 % 2) * u * 0.5;
        g.setColor(new Color(0, 0, 0, 70));
        g.fill(new Ellipse2D.Double(x - u, oy + pos.row() * T + T - 2 * u, 10 * u, 2 * u));
        for (int j = 0; j < SPRITE.length; j++) {
            for (int i = 0; i < 8; i++) {
                Color c = PAL.get(SPRITE[j].charAt(i));
                if (c == null) continue;
                g.setColor(c);
                g.fillRect((int) (x + i * u), (int) (y + j * u), (int) Math.ceil(u), (int) Math.ceil(u));
            }
        }
        if (dead) {   // tebasan cakar + kilatan merah
            if (fall < 14) {
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(Math.max(2, T / 16f)));
                int px = ox + pos.col() * T, py = oy + pos.row() * T, len = Math.min(T, fall * T / 6);
                for (int i = 0; i < 3; i++) {
                    int sx = px + i * T / 4;
                    g.drawLine(sx + T / 2, py, sx + T / 2 - len / 2, py + len);
                }
                g.setStroke(new BasicStroke(1));
            }
            g.setColor(new Color(200, 0, 0, Math.max(30, 130 - fall * 6)));
            g.fillRect(ox, oy, m.width() * T, m.height() * T);
        }
    }

    /** Pop-up Game Over dengan tombol Ulangi dan Home. */
    static final class GameOverPanel extends JPanel {
        GameOverPanel(Runnable retry, Runnable home) {
            super(new GridLayout(0, 1, 0, 8));
            setBackground(new Color(40, 10, 10));
            setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(new Color(180, 40, 40), 4), new EmptyBorder(14, 28, 14, 28)));
            JLabel title = new JLabel("GAME OVER", SwingConstants.CENTER);
            title.setFont(new Font(Font.MONOSPACED, Font.BOLD, 28));
            title.setForeground(new Color(255, 90, 80));
            add(title);
            add(button("ULANGI", new Color(90, 150, 50), retry));
            add(button("HOME", new Color(122, 84, 40), home));
            setVisible(false);
        }

        private static JButton button(String text, Color color, Runnable action) {
            JButton b = new JButton(text);
            b.setFont(new Font(Font.MONOSPACED, Font.BOLD, 16));
            b.setBackground(color);
            b.setForeground(Color.WHITE);
            b.setOpaque(true);
            b.setBorderPainted(false);
            b.setFocusable(false);
            b.addActionListener(e -> action.run());
            return b;
        }
    }
}



