/**
 * ES234317-Algorithm and Data Structures
 * Semester Ganjil, 2026/2027
 * Group Capstone Project
 * Group #8 (ARVIN)
 * 1 - 5026251010 - Vivin Setyowati (vivinst)
 * 2 - 5026251042 - Meyka Arin Naya Hanifah (meykaarin042)
 */

package maze;

import java.util.*;

public final class Maze {
    private final List<String> rows;
    private final Cell start;
    private final Cell exit;

    public Maze(String... lines) {
        rows = List.of(lines);
        if (rows.isEmpty() || rows.get(0).isEmpty()) {
            throw new IllegalArgumentException("Supply a non-empty map.");
        }
        Cell s = null;
        Cell e = null;
        for (int r = 0; r < height(); r++) {
            String line = rows.get(r);
            if (line.length() != width() || !line.matches("[.#SE]+")) {
                throw new IllegalArgumentException("Check row widths and map symbols.");
            }
            for (int c = 0; c < width(); c++) {
                char symbol = line.charAt(c);
                if (symbol == 'S') {
                    if (s != null) throw new IllegalArgumentException("Multiple starts.");
                    s = new Cell(r, c);
                }
                if (symbol == 'E') {
                    if (e != null) throw new IllegalArgumentException("Multiple exits.");
                    e = new Cell(r, c);
                }
            }
        }
        if (s == null || e == null) throw new IllegalArgumentException("Require S and E.");
        start = s;
        exit = e;
    }

    public int height() { return rows.size(); }
    public int width() { return rows.get(0).length(); }
    public Cell start() { return start; }
    public Cell exit() { return exit; }

    public boolean open(Cell p) {
        return p.row() >= 0 && p.row() < height() && p.col() >= 0 && p.col() < width()
                && rows.get(p.row()).charAt(p.col()) != '#';
    }
    
    /** Legal destinations one move from an open cell.
     * Urutan pemeriksaan arah adalah atas, bawah, kiri, kanan.
     */
    public List<Cell> neighbours(Cell p) {
        List<Cell> result = new ArrayList<>();

        if (!open(p)) {
            return List.of();
        }

        int[][] directions = {
            {-1, 0}, // atas
            {1, 0},  // bawah
            {0, -1}, // kiri
            {0, 1}   // kanan
        };

        for (int[] direction : directions) {
            Cell next = p.offset(direction[0], direction[1]);

            if (open(next)) {
                result.add(next);
            }
        }
        return result;
    }
}
