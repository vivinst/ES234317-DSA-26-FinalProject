/**
 * ES234317-Algorithm and Data Structures
 * Semester Ganjil, 2026/2027
 * Group Capstone Project
 * Group #8 (ARVIN)
 * 1 - 5026251010 - Vivin Setyowati (vivinst)
 * 2 - 5026251042 - Meyka Arin Naya Hanifah (meykaarin042)
 */

package maze;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.swing.SwingUtilities;

/** 8-bit / Minecraft-style sound effects and background music synthesised in code, so no audio files are needed. */
final class SoundFx {
    private static final float RATE = 22050f;
    private static final AudioFormat FORMAT = new AudioFormat(RATE, 16, 1, true, false);
    private static final Random RNG = new Random();
    private final Map<String, byte[]> bank = new HashMap<>();
    private boolean enabled = true;
    private Clip music;                 // current background music loop; null until started
    private final Map<String, byte[]> songs = new java.util.concurrent.ConcurrentHashMap<>();
    private String mood = "menu";       // which song should play: "menu" (calm) or "game" (energetic)
    private String playing;             // mood of the song that is playing right now
    private boolean musicStarted;       // becomes true once the intro jingle is over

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

        // Finale: big triumphant fanfare when the golden key opens the door of the house.
        double[] run = concat(
                chip(523, 523, 100, .5, .40, 0, 0), chip(659, 659, 100, .5, .40, 0, 0),
                chip(784, 784, 100, .5, .40, 0, 0), chip(1047, 1047, 100, .5, .40, 0, 0),
                chip(784, 784, 80, .5, .40, 0, 0), chip(1047, 1047, 80, .5, .40, 0, 0),
                chip(1319, 1319, 140, .5, .40, 0, 0), chip(1568, 1568, 260, .5, .40, 0, 0));
        double[] bigChord = mix(chip(2093, 2093, 1100, .25, .30, 6, 10),
                mix(bell(1047, 1200, .45), mix(bell(784, 1200, .40), mix(bell(523, 1200, .40), bell(1319, 1200, .35)))));
        double[] twinkle = concat(bell(2093, 80, .35), bell(2637, 80, .35), bell(3136, 80, .35),
                bell(3520, 80, .35), bell(4186, 300, .30));
        bank.put("finale", pcm(concat(run, mix(bigChord, new double[0]), twinkle)));

        // Background music starts by itself shortly after the game opens (after the intro jingle)
        // and loops until the window is closed.
        startMusic(1800);
    }

    /** Sound on/off. Pauses or resumes the background music together with the effects. */
    boolean toggle() {
        enabled = !enabled;
        if (music != null) {
            if (enabled) music.loop(Clip.LOOP_CONTINUOUSLY); else music.stop();
        }
        return enabled;
    }

    void play(String name) {
        // The song follows the game by itself: entering a level -> energetic song,
        // pressing START on the intro (opens the level map) -> calm song.
        if (name.equals("level")) setMusic("game");
        else if (name.equals("start") || name.equals("finale")) setMusic("menu");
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

    // ---- background music ----

    /** Builds the songs on a background thread (so the window opens fast), then loops them forever. */
    private void startMusic(int delayMs) {
        Thread builder = new Thread(() -> {
            songs.put("menu", pcm(buildMusic()));
            songs.put("game", pcm(buildGameMusic()));
            try { Thread.sleep(delayMs); } catch (InterruptedException ignored) { }
            SwingUtilities.invokeLater(() -> { musicStarted = true; applyMusic(); });
        }, "music-builder");
        builder.setDaemon(true);
        builder.start();
    }

    /** Choose which song plays: "menu" for the intro and level map, "game" while playing a maze. */
    void setMusic(String newMood) {
        mood = newMood;
        applyMusic();
    }

    /** Starts the wanted song, or swaps to it if a different song is playing. */
    private void applyMusic() {
        byte[] data = songs.get(mood);
        if (!musicStarted || data == null || mood.equals(playing)) return;
        if (music != null) { music.stop(); music.close(); music = null; playing = null; }
        try {
            Clip clip = AudioSystem.getClip();
            clip.open(FORMAT, data, 0, data.length);
            music = clip;
            playing = mood;
            if (enabled) clip.loop(Clip.LOOP_CONTINUOUSLY);   // plays until the program ends
        } catch (Exception | LinkageError ignored) {
            music = null;   // no audio device: no music, game still works
        }
    }

    /**
     * Calm, Minecraft-like piano loop (about 27 s, 72 BPM): a soft pad and bass under a rolling
     * arpeggio with a slow melody on top. Chords: Cmaj7 - Am7 - Fmaj7 - G6 - Cmaj7 - Em7 - Fmaj7 - G.
     * Notes that ring past the last bar wrap around to the start, so the loop has no gap or click.
     */
    static double[] buildMusic() {
        final double beat = 60.0 / 72.0;
        final int bars = 8;
        final int barN = (int) Math.round(RATE * beat * 4);
        final int total = barN * bars;
        double[] out = new double[total];

        double[][] arp = {
            {261.63, 329.63, 392.00, 493.88},   // Cmaj7
            {220.00, 261.63, 329.63, 392.00},   // Am7
            {174.61, 220.00, 261.63, 329.63},   // Fmaj7
            {196.00, 246.94, 293.66, 329.63},   // G6
            {261.63, 329.63, 392.00, 493.88},   // Cmaj7
            {164.81, 196.00, 246.94, 293.66},   // Em7
            {174.61, 220.00, 261.63, 329.63},   // Fmaj7
            {196.00, 246.94, 293.66, 392.00}    // G
        };
        double[] bass = {130.81, 110.00, 87.31, 98.00, 130.81, 82.41, 87.31, 98.00};
        int[] pattern = {0, 2, 1, 3, 2, 1, 3, 2};   // which chord note each eighth note plays
        // Melody: {bar, beat, frequency, length in ms}
        double[][] melody = {
            {0, 0, 659.25, 2300}, {0, 2, 587.33, 1700},
            {1, 0, 523.25, 2300}, {1, 2, 659.25, 1700},
            {2, 0, 440.00, 2300}, {2, 2, 523.25, 1700},
            {3, 0, 587.33, 2300}, {3, 2, 493.88, 1700},
            {4, 0, 783.99, 2300}, {4, 2, 659.25, 1700},
            {5, 0, 587.33, 2300}, {5, 2, 493.88, 1700},
            {6, 0, 523.25, 2300}, {6, 2, 440.00, 1700},
            {7, 0, 493.88, 2300}, {7, 2, 587.33, 1700}
        };

        int step = barN / 8;
        for (int b = 0; b < bars; b++) {
            int start = b * barN;
            mixWrap(out, bassTone(bass[b], 3000, .30), start);
            for (int i = 0; i < 3; i++) {
                mixWrap(out, padTone(arp[b][i], (int) (barN * 1.15 / RATE * 1000), .06), start - barN / 20);
            }
            for (int i = 0; i < 8; i++) {
                mixWrap(out, piano(arp[b][pattern[i]], 1500, i % 2 == 0 ? .20 : .15), start + i * step);
            }
        }
        for (double[] m : melody) {
            mixWrap(out, piano(m[2], (int) m[3], .30), (int) (m[0] * barN + m[1] * beat * RATE));
        }

        // Keep it a quiet background: sound effects stay clearly audible on top.
        double peak = 0;
        for (double v : out) peak = Math.max(peak, Math.abs(v));
        double gain = 0.70 / peak;
        for (int i = 0; i < out.length; i++) out[i] *= gain;
        return out;
    }

    /**
     * Energetic chiptune adventure loop for playing a maze (about 27 s, 140 BPM): driving square-wave
     * bass, fast arpeggio, drums, and a catchy lead melody. Chords: Am - F - C - G (twice), then
     * F - C - G - Am - F - C - Dm - G. Notes and drum tails that ring past the end wrap to the start.
     */
    static double[] buildGameMusic() {
        final double beat = 60.0 / 140.0;
        final int bars = 16;
        final int barN = (int) Math.round(RATE * beat * 4);
        final int beatN = barN / 4, eighthN = barN / 8, sixteenthN = barN / 16;
        final int eighthMs = (int) (beat * 500);
        double[] out = new double[barN * bars];

        int[] prog = {0, 1, 2, 3, 0, 1, 2, 3, 1, 2, 3, 0, 1, 2, 4, 3};   // 0 Am, 1 F, 2 C, 3 G, 4 Dm
        double[] root = {110.00, 87.31, 130.81, 98.00, 146.83};
        double[][] arp = {
            {440.00, 523.25, 659.25, 523.25},
            {349.23, 440.00, 523.25, 440.00},
            {392.00, 523.25, 659.25, 523.25},
            {392.00, 493.88, 587.33, 493.88},
            {349.23, 440.00, 587.33, 440.00}
        };
        int[] octave = {1, 1, 1, 2, 1, 1, 1, 2};
        // Lead melody: {bar, start (in eighth notes), length (eighth notes), frequency}
        double[][] lead = {
            {0, 0, 1, 659.25}, {0, 1, 1, 880.00}, {0, 2, 2, 1046.50}, {0, 4, 1, 987.77}, {0, 5, 1, 880.00}, {0, 6, 2, 659.25},
            {1, 0, 1, 698.46}, {1, 1, 1, 880.00}, {1, 2, 2, 1046.50}, {1, 4, 2, 880.00}, {1, 6, 2, 698.46},
            {2, 0, 1, 659.25}, {2, 1, 1, 783.99}, {2, 2, 2, 1046.50}, {2, 4, 1, 987.77}, {2, 5, 1, 783.99}, {2, 6, 2, 659.25},
            {3, 0, 2, 587.33}, {3, 2, 1, 783.99}, {3, 3, 1, 987.77}, {3, 4, 4, 1174.66},
            {4, 0, 1, 659.25}, {4, 1, 1, 880.00}, {4, 2, 2, 1046.50}, {4, 4, 1, 987.77}, {4, 5, 1, 880.00}, {4, 6, 2, 783.99},
            {5, 0, 1, 698.46}, {5, 1, 1, 880.00}, {5, 2, 2, 1046.50}, {5, 4, 2, 880.00}, {5, 6, 2, 698.46},
            {6, 0, 1, 659.25}, {6, 1, 1, 783.99}, {6, 2, 2, 1046.50}, {6, 4, 1, 987.77}, {6, 5, 1, 783.99}, {6, 6, 2, 659.25},
            {7, 0, 2, 1174.66}, {7, 2, 2, 987.77}, {7, 4, 2, 783.99}, {7, 6, 2, 587.33},
            {8, 0, 2, 880.00}, {8, 2, 2, 1046.50}, {8, 4, 2, 1396.91}, {8, 6, 2, 1046.50},
            {9, 0, 2, 783.99}, {9, 2, 2, 1046.50}, {9, 4, 2, 1318.51}, {9, 6, 2, 1046.50},
            {10, 0, 2, 987.77}, {10, 2, 2, 1174.66}, {10, 4, 2, 1567.98}, {10, 6, 2, 1174.66},
            {11, 0, 1, 880.00}, {11, 1, 1, 1046.50}, {11, 2, 1, 1318.51}, {11, 3, 1, 1046.50}, {11, 4, 4, 880.00},
            {12, 0, 2, 880.00}, {12, 2, 2, 1046.50}, {12, 4, 2, 1396.91}, {12, 6, 2, 1046.50},
            {13, 0, 2, 783.99}, {13, 2, 2, 1046.50}, {13, 4, 2, 1318.51}, {13, 6, 2, 1046.50},
            {14, 0, 2, 1174.66}, {14, 2, 2, 1396.91}, {14, 4, 2, 880.00}, {14, 6, 2, 1174.66},
            {15, 0, 1, 783.99}, {15, 1, 1, 987.77}, {15, 2, 1, 1174.66}, {15, 3, 1, 1567.98}, {15, 4, 4, 1174.66}
        };

        for (int b = 0; b < bars; b++) {
            int start = b * barN, ch = prog[b];
            for (int e = 0; e < 8; e++) {   // driving bass, octave jump on the last eighth of each half bar
                double f = root[ch] * octave[e];
                mixWrap(out, chip(f, f, (int) (eighthMs * 0.9), .5, .30, 0, 0), start + e * eighthN);
            }
            for (int i = 0; i < 16; i++) {  // sixteenth-note arpeggio
                double f = arp[ch][i % 4];
                mixWrap(out, chip(f, f, (int) (eighthMs * 0.45), .25, .08, 0, 0), start + i * sixteenthN);
            }
            for (int beatNo = 0; beatNo < 4; beatNo++) {   // drums: kick on 1 and 3, snare on 2 and 4
                int at = start + beatNo * beatN;
                if (beatNo % 2 == 0) mixWrap(out, thud(170, 45, 120, .70), at);
                else mixWrap(out, mix(noise(100, .50, .50), tok(190, 80, .15)), at);
            }
            for (int e = 0; e < 8; e++) {   // hi-hat on every eighth, louder on the off-beats
                mixWrap(out, noise(30, e % 2 == 1 ? .30 : .18, .97), start + e * eighthN);
            }
        }
        for (double[] n : lead) {
            int ms = (int) (n[2] * eighthMs * 0.92);
            boolean longNote = n[2] >= 4;
            mixWrap(out, chip(n[3], n[3], ms, .25, .30, longNote ? 6 : 0, longNote ? 5 : 0),
                    (int) (n[0] * barN + n[1] * eighthN));
        }

        double peak = 0;
        for (double v : out) peak = Math.max(peak, Math.abs(v));
        double gain = 0.70 / peak;
        for (int i = 0; i < out.length; i++) out[i] *= gain;
        return out;
    }

    /** Soft piano-like note: sine with fading overtones and a gentle exponential decay. */
    private static double[] piano(double f, int ms, double vol) {
        int n = (int) (RATE * ms / 1000.0);
        double[] s = new double[n];
        for (int i = 0; i < n; i++) {
            double t = i / (double) RATE;
            double v = Math.sin(2 * Math.PI * f * t)
                    + 0.35 * Math.sin(4 * Math.PI * f * t) * Math.exp(-t * 5)
                    + 0.12 * Math.sin(6 * Math.PI * f * t) * Math.exp(-t * 8);
            s[i] = v * vol * Math.exp(-t * 2.6) * Math.min(1.0, i / (RATE * 0.004));
        }
        return s;
    }

    /** Bass note: sine plus a strong second harmonic so small speakers can still play it. */
    private static double[] bassTone(double f, int ms, double vol) {
        int n = (int) (RATE * ms / 1000.0);
        double[] s = new double[n];
        for (int i = 0; i < n; i++) {
            double t = i / (double) RATE;
            double v = Math.sin(2 * Math.PI * f * t) + 0.6 * Math.sin(4 * Math.PI * f * t);
            s[i] = v * vol * Math.exp(-t * 1.1) * Math.min(1.0, i / (RATE * 0.01));
        }
        return s;
    }

    /** Warm pad: triangle wave that swells in and out over about one bar. */
    private static double[] padTone(double f, int ms, double vol) {
        int n = (int) (RATE * ms / 1000.0);
        double[] s = new double[n];
        double ph = 0;
        for (int i = 0; i < n; i++) {
            double t = i / (double) n;
            ph += 2 * Math.PI * f / RATE;
            double env = Math.sin(Math.PI * t);
            s[i] = (2 / Math.PI) * Math.asin(Math.sin(ph)) * vol * env * env;
        }
        return s;
    }

    /** Adds 'src' into 'dst' starting at sample 'at', wrapping around the end (for seamless loops). */
    private static void mixWrap(double[] dst, double[] src, int at) {
        int len = dst.length;
        for (int i = 0; i < src.length; i++) {
            dst[Math.floorMod(at + i, len)] += src[i];
        }
    }

    // ---- sound effects ----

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