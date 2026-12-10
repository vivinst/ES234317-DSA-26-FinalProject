/**
 * ES234317-Algorithm and Data Structures
 * Semester Ganjil, 2026/2027
 * Group Capstone Project
 * Group #8 (ARVIN)
 * 1 - 5026251010 - Vivin Setyowati (vivinst)
 * 2 - 5026251042 - Meyka Arin Naya Hanifah (meykaarin042)
 */

package maze;

import java.awt.Color;
import java.util.List;
import java.util.Map;

/**
 * The playable characters. Every hero is 8 x 12 "pixels" and only uses the letters
 * H (hair), S (skin), W (white of the eye), B (eye), M (mouth), C (shirt), P (trousers), G (boots),
 * so the same "charred" palette used when a hero burns works for every character.
 */
final class Heroes {
    record Hero(String name, String tagline, String[] sprite, Map<Character, Color> palette) { }

    private static final String[] STEVE_ROWS = {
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
    private static final String[] ALEX_ROWS = {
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
    private static final String[] KNIGHT_ROWS = {
        "HHHHHHHH",
        "HHHHHHHH",
        "HHSSSSHH",
        "HSBSSBSH",
        "HSSMMSSH",
        "CCCCCCCC",
        "CCCCCCCC",
        "CCCCCCCC",
        ".PPPPPP.",
        ".PP..PP.",
        ".PP..PP.",
        ".GG..GG."
    };
    private static final String[] NINJA_ROWS = {
        "HHHHHHHH",
        "HHHHHHHH",
        "HHHHHHHH",
        "HSBSSBSH",
        "HHHHHHHH",
        "CMMMMMMC",
        "CCCCCCCC",
        "CCCCCCCC",
        ".PPPPPP.",
        ".PP..PP.",
        ".PP..PP.",
        ".GG..GG."
    };

    static final List<Hero> ALL = List.of(
        new Hero("Steve", "Classic hero", STEVE_ROWS, Map.of(
            'H', new Color(74, 46, 24), 'S', new Color(198, 134, 100), 'W', Color.WHITE,
            'B', new Color(60, 60, 200), 'M', new Color(120, 60, 50), 'C', new Color(0, 170, 170),
            'P', new Color(70, 50, 160), 'G', new Color(110, 110, 110))),
        new Hero("Alex", "Brave explorer", ALEX_ROWS, Map.of(
            'H', new Color(225, 125, 40), 'S', new Color(214, 160, 125), 'W', Color.WHITE,
            'B', new Color(40, 120, 60), 'M', new Color(160, 80, 70), 'C', new Color(60, 160, 70),
            'P', new Color(120, 82, 48), 'G', new Color(80, 60, 40))),
        new Hero("Knight", "Shiny armor", KNIGHT_ROWS, Map.of(
            'H', new Color(150, 156, 168), 'S', new Color(205, 150, 115), 'W', Color.WHITE,
            'B', new Color(40, 60, 120), 'M', new Color(120, 60, 50), 'C', new Color(190, 196, 208),
            'P', new Color(80, 86, 100), 'G', new Color(55, 58, 66))),
        new Hero("Zombie", "Undead, but kind", STEVE_ROWS, Map.of(
            'H', new Color(36, 62, 44), 'S', new Color(96, 150, 84), 'W', new Color(235, 235, 205),
            'B', new Color(30, 30, 30), 'M', new Color(50, 80, 40), 'C', new Color(0, 150, 160),
            'P', new Color(62, 60, 150), 'G', new Color(60, 60, 70))),
        new Hero("Ninja", "Silent and swift", NINJA_ROWS, Map.of(
            'H', new Color(32, 32, 38), 'S', new Color(215, 170, 135), 'W', Color.WHITE,
            'B', new Color(20, 20, 24), 'M', new Color(210, 40, 50), 'C', new Color(46, 46, 56),
            'P', new Color(34, 34, 42), 'G', new Color(22, 22, 26))));

    /** The hero the player picked. Everything that draws the player reads this. */
    static Hero current = ALL.get(0);

    private Heroes() { }
}