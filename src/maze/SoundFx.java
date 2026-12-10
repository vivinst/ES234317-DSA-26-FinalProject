package maze;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** 8-bit / Minecraft-style sound effects synthesised in code, so no audio files are needed. */
final class SoundFx {
    private static final float RATE = 22050f;
    private static final AudioFormat FORMAT = new AudioFormat(RATE, 16, 1, true, false);
    private static final Random RNG = new Random();
    private final Map<String, byte[]> bank = new HashMap<>();
    private boolean enabled = true;

    SoundFx() {
        // Footstep: marimba "tok". Each variant is a different note of a happy pentatonic scale,
        // so walking around plays a little tune.
        double[] scale = {392, 440, 523, 587, 659};
        for (int i = 0; i < scale.length; i++) {
            bank.put("step" + i, pcm(mix(tok(scale[i], 130, .38), noise(10, .25, .9))));
        }
        // Explosion (TNT / creeper style): bright blast fading to rumble, sub-bass, crackle tail.
        bank.put("explosion", pcm(explosion(900, .75)));
        // Bump: the explosion is on the wall-hit slot for testing.
        // To go back to the normal "dug-dug" knock, use "bump_thud" in the line below.
        bank.put("bump_thud", pcm(mix(mix(thud(180, 60, 130, .85), mix(noise(45, .6, .30), tok(220, 60, .30))),
                concat(new double[(int) (RATE * 0.085)], thud(140, 75, 90, .40)))));
        bank.put("bump", bank.get("explosion"));
        // Burning: whoosh of flames, then sizzling crackle.
        bank.put("burn", pcm(mix(fire(1000, .55), whoosh(260))));
        // Hint: glittery XP-orb sparkle, four rising bell notes.
        bank.put("hint", pcm(concat(bell(988, 80, .85), bell(1319, 80, .85),
                bell(1760, 80, .85), bell(2349, 260, .85))));
        // Click: wooden pickaxe tick.
        bank.put("click", pcm(mix(noise(30, .55, .85), chip(900, 450, 40, .5, .30, 0, 0))));
        // Victory: level-up fanfare melody with a shimmering final chord and sparkles.
        double[] melody = concat(
                chip(523, 523, 90, .5, .40, 0, 0), chip(659, 659, 90, .5, .40, 0, 0),
                chip(784, 784, 90, .5, .40, 0, 0), chip(1047, 1047, 130, .5, .40, 0, 0),
                chip(784, 784, 90, .5, .40, 0, 0), chip(1047, 1047, 130, .5, .40, 0, 0));
        double[] chord = mix(chip(1319, 1319, 520, .25, .35, 6, 8),
                mix(bell(659, 560, .30), mix(bell(523, 560, .30), bell(1047, 560, .25))));
        double[] sparkle = concat(bell(1568, 70, .30), bell(2093, 70, .30), bell(2637, 70, .30), bell(3136, 220, .30));
        bank.put("win", pcm(concat(melody, mix(chord, new double[0]), sparkle)));
        // New maze: magical whoosh then an "enchant" arpeggio.
        bank.put("level", pcm(concat(whoosh(320), bell(784, 80, .70), bell(1047, 80, .70), bell(1568, 240, .70))));

        // ---- New sounds for the intro screen and the treasure chest ----

        // Chest rattle: three wooden knocks while the chest shakes.
        double[] rattle = new double[(int) (RATE * 0.62)];
        for (int i = 0; i < 3; i++) {
            mixAt(rattle, mix(thud(170, 70, 80, .55), tok(260, 90, .25)), (int) (RATE * 0.16 * i));
        }
        bank.put("rattle", pcm(rattle));
        // Chest creak: rusty hinge while the lid lifts, ending with a soft latch click.
        bank.put("creak", pcm(concat(creak(420, .8), noise(25, .5, .85))));
        // Key: a glittery metal jingle followed by a warm chord.
        double[] jingle = new double[(int) (RATE * 0.9)];
        double[] keyNotes = {2093, 2637, 3136, 2637, 3520, 3136};
        for (int i = 0; i < keyNotes.length; i++) {
            mixAt(jingle, bell(keyNotes[i], 150, .45), (int) (RATE * 0.055 * i));
        }
        mixAt(jingle, mix(bell(1047, 600, .40), bell(1568, 600, .35)), (int) (RATE * 0.30));
        bank.put("key", pcm(jingle));
        // Intro: short heroic title jingle played when the game opens.
        bank.put("intro", pcm(concat(
                chip(392, 392, 110, .5, .35, 0, 0), chip(523, 523, 110, .5, .35, 0, 0),
                chip(659, 659, 110, .5, .35, 0, 0), chip(784, 784, 110, .5, .35, 0, 0),
                chip(659, 659, 90, .5, .35, 0, 0), chip(784, 784, 90, .5, .35, 0, 0),
                mix(chip(1047, 1047, 420, .25, .35, 6, 8), mix(bell(523, 460, .30), bell(784, 460, .25))))));
        // Start button: pickaxe tick, then three quick rising notes.
        bank.put("start", pcm(concat(
                mix(noise(30, .55, .85), chip(900, 450, 40, .5, .30, 0, 0)),
                chip(659, 659, 70, .5, .35, 0, 0), chip(988, 988, 70, .5, .35, 0, 0),
                mix(chip(1319, 1319, 220, .25, .35, 6, 8), bell(1319, 240, .30)))));
    }

    boolean toggle() { enabled = !enabled; return enabled; }

    void play(String name) {
        if (!enabled) return;
        if (name.equals("step")) name = "step" + RNG.nextInt(5);
        byte[] data = bank.get(name);
        if (data == null) return;
        try {
            Clip clip = AudioSystem.getClip();
            clip.open(FORMAT, data, 0, data.length);
            clip.addLineListener(e -> { if (e.getType() == LineEvent.Type.STOP) clip.close(); });
            clip.start();
        } catch (Exception | LinkageError ignored) {
            // No audio device available: the game simply stays silent.
        }
    }

    /** Marimba / wood-block tap: fast-decaying sine plus a short high overtone. */
    private static double[] tok(double f, int ms, double vol) {
        int n = (int) (RATE * ms / 1000.0);
        double[] s = new double[n];
        for (int i = 0; i < n; i++) {
            double t = i / (double) RATE;
            double v = Math.sin(2 * Math.PI * f * t) * Math.exp(-t * 32)
                    + 0.35 * Math.sin(2 * Math.PI * 4 * f * t) * Math.exp(-t * 95);
            s[i] = v * vol * Math.min(1.0, i / (RATE * 0.001));
        }
        return s;
    }

    /** Solid impact thud: a sine that drops quickly in pitch and dies out fast. */
    private static double[] thud(double f0, double f1, int ms, double vol) {
        int n = (int) (RATE * ms / 1000.0);
        double[] s = new double[n];
        double ph = 0;
        for (int i = 0; i < n; i++) {
            double t = i / (double) RATE;
            ph += (f1 + (f0 - f1) * Math.exp(-t * 40)) / RATE;
            s[i] = Math.tanh(1.5 * Math.sin(2 * Math.PI * ph) * Math.exp(-t * 22)) * 0.75 * vol
                    * Math.min(1.0, i / (RATE * 0.001));
        }
        return s;
    }

    /** Explosion: noise whose brightness falls fast, a sub-bass drop and a crackling tail. */
    private static double[] explosion(int ms, double vol) {
        int n = (int) (RATE * ms / 1000.0);
        double[] s = new double[n];
        double y = 0, ph = 0, crack = 0;
        for (int i = 0; i < n; i++) {
            double t = i / (double) n;
            double ts = i / (double) RATE;
            y += (0.03 + 0.6 * Math.exp(-ts * 9)) * ((RNG.nextDouble() * 2 - 1) - y);
            ph += (30 + 70 * Math.exp(-ts * 7)) / RATE;
            crack *= 0.93;
            if (ts > 0.08 && RNG.nextDouble() < 0.004 * Math.exp(-ts * 3)) {
                crack = (RNG.nextBoolean() ? 1 : -1) * (0.4 + 0.5 * RNG.nextDouble());
            }
            double v = y * 1.6 * Math.exp(-ts * 5.5) + Math.sin(2 * Math.PI * ph) * 0.9 * Math.exp(-ts * 4)
                    + crack * 0.35;
            s[i] = Math.tanh(v * 1.6) * 0.8 * vol * Math.min(1.0, i / (RATE * 0.001))
                    * Math.min(1.0, (1 - t) / 0.1);
        }
        return s;
    }

    /** Fire: bright hissing noise with random crackles and pops that fades out. */
    private static double[] fire(int ms, double vol) {
        int n = (int) (RATE * ms / 1000.0);
        double[] s = new double[n];
        double y = 0, pop = 1, crack = 0;
        for (int i = 0; i < n; i++) {
            double t = i / (double) n;
            if (i % 400 == 0) pop = 0.3 + 0.7 * RNG.nextDouble();
            y += 0.5 * ((RNG.nextDouble() * 2 - 1) - y);
            crack *= 0.9;
            if (RNG.nextDouble() < 0.003) crack = (RNG.nextBoolean() ? 1 : -1) * (0.5 + 0.4 * RNG.nextDouble());
            s[i] = (y * pop * 0.7 + crack * 0.6) * vol * Math.pow(1 - t, 1.3) * Math.min(1.0, i / (RATE * 0.01));
        }
        return s;
    }

    /** Chiptune square wave. duty: pulse width, vibHz/vibDepth: pitch wobble in Hz. */
    private static double[] chip(double f0, double f1, int ms, double duty, double vol,
                                 double vibHz, double vibDepth) {
        int n = (int) (RATE * ms / 1000.0);
        double[] s = new double[n];
        double ph = 0;
        for (int i = 0; i < n; i++) {
            double t = i / (double) n;
            double f = f0 + (f1 - f0) * t + vibDepth * Math.sin(2 * Math.PI * vibHz * i / RATE);
            ph += f / RATE;
            ph -= Math.floor(ph);
            double env = Math.min(1.0, i / (RATE * 0.003)) * Math.min(1.0, (1 - t) / 0.25);
            s[i] = (ph < duty ? 0.6 : -0.6) * vol * env;
        }
        return s;
    }

    /** Bell / glass ping: sine with two harmonics and an exponential decay. */
    private static double[] bell(double f, int ms, double vol) {
        int n = (int) (RATE * ms / 1000.0);
        double[] s = new double[n];
        for (int i = 0; i < n; i++) {
            double t = i / (double) RATE;
            double env = Math.min(1.0, i / (RATE * 0.002)) * Math.exp(-t * 28000.0 / ms);
            double v = Math.sin(2 * Math.PI * f * t) + .5 * Math.sin(4 * Math.PI * f * t)
                    + .25 * Math.sin(6.02 * Math.PI * f * t);
            s[i] = v * 0.57 * vol * env;
        }
        return s;
    }

    private static double[] noise(int ms, double vol, double smooth) {
        int n = (int) (RATE * ms / 1000.0);
        double[] s = new double[n];
        double y = 0;
        for (int i = 0; i < n; i++) {
            double t = i / (double) n;
            y += smooth * ((RNG.nextDouble() * 2 - 1) - y);
            s[i] = y * vol * Math.pow(1 - t, 2);
        }
        return s;
    }

    /** Whoosh: noise that opens from dull to bright, with a rising tone underneath. */
    private static double[] whoosh(int ms) {
        int n = (int) (RATE * ms / 1000.0);
        double[] s = new double[n];
        double y = 0, ph = 0;
        for (int i = 0; i < n; i++) {
            double t = i / (double) n;
            y += (0.03 + 0.5 * t) * ((RNG.nextDouble() * 2 - 1) - y);
            ph += (250 + 900 * t * t) / RATE;
            double env = Math.sin(Math.PI * t);
            s[i] = (y * 0.9 + Math.sin(2 * Math.PI * ph) * 0.25) * 0.55 * env;
        }
        return s;
    }

    /** Rusty hinge: a low saw tone that slides upward with a rough wobble, mixed with a little noise. */
    private static double[] creak(int ms, double vol) {
        int n = (int) (RATE * ms / 1000.0);
        double[] s = new double[n];
        double ph = 0, y = 0;
        for (int i = 0; i < n; i++) {
            double t = i / (double) n;
            double f = 150 + 220 * t + 40 * Math.sin(2 * Math.PI * 23 * i / RATE);
            ph += f / RATE;
            ph -= Math.floor(ph);
            y += 0.2 * ((RNG.nextDouble() * 2 - 1) - y);
            s[i] = ((2 * ph - 1) * 0.35 + y * 0.35) * vol * Math.sin(Math.PI * t);
        }
        return s;
    }

    private static double[] mix(double[] a, double[] b) {
        double[] out = new double[Math.max(a.length, b.length)];
        for (int i = 0; i < a.length; i++) out[i] += a[i];
        for (int i = 0; i < b.length; i++) out[i] += b[i];
        return out;
    }

    /** Adds 'src' into 'dst' starting at sample 'at' (anything past the end of dst is cut off). */
    private static void mixAt(double[] dst, double[] src, int at) {
        for (int i = 0; i < src.length && at + i < dst.length; i++) dst[at + i] += src[i];
    }

    private static double[] concat(double[]... parts) {
        int total = 0;
        for (double[] p : parts) total += p.length;
        double[] out = new double[total];
        int at = 0;
        for (double[] p : parts) { System.arraycopy(p, 0, out, at, p.length); at += p.length; }
        return out;
    }

    private static byte[] pcm(double[] samples) {
        byte[] out = new byte[samples.length * 2];
        for (int i = 0; i < samples.length; i++) {
            short v = (short) (Math.max(-1, Math.min(1, samples[i])) * 30000);
            out[2 * i] = (byte) v;
            out[2 * i + 1] = (byte) (v >> 8);
        }
        return out;
    }
}