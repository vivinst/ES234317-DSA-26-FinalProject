/**
 * ES234317-Algorithm and Data Structures
 * Semester Ganjil, 2026/2027
 * Group Capstone Project
 * Group #8 (ARVIN)
 * 1 - 5026251010 - Vivin Setyowati (vivinst)
 * 2 - 5026251042 - Meyka Arin Naya Hanifah (meykaarin042)
 */

package maze;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Builds a random, always-solvable maze: S at top-left, E at bottom-right. */
final class MazeGenerator {
    private static final int[][] STEP = {{-2, 0}, {2, 0}, {0, -2}, {0, 2}};

    private MazeGenerator() { }

    /** height and width must be odd and at least 5. */
    static String[] generate(int height, int width, Random rnd) {
        char[][] g = new char[height][width];
        for (char[] row : g) java.util.Arrays.fill(row, '#');

        // Randomised depth-first carving over cells with even row and column.
        boolean[][] seen = new boolean[height][width];
        ArrayDeque<int[]> stack = new ArrayDeque<>();
        g[0][0] = '.';
        seen[0][0] = true;
        stack.push(new int[]{0, 0});
        while (!stack.isEmpty()) {
            int[] cur = stack.peek();
            List<int[]> options = new ArrayList<>();
            for (int[] s : STEP) {
                int nr = cur[0] + s[0], nc = cur[1] + s[1];
                if (nr >= 0 && nr < height && nc >= 0 && nc < width && !seen[nr][nc]) {
                    options.add(new int[]{nr, nc, cur[0] + s[0] / 2, cur[1] + s[1] / 2});
                }
            }
            if (options.isEmpty()) { stack.pop(); continue; }
            int[] pick = options.get(rnd.nextInt(options.size()));
            g[pick[2]][pick[3]] = '.';
            g[pick[0]][pick[1]] = '.';
            seen[pick[0]][pick[1]] = true;
            stack.push(new int[]{pick[0], pick[1]});
        }

        // Knock out a few walls so some mazes have loops (equal-length routes).
        List<int[]> walls = new ArrayList<>();
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                if (g[r][c] == '#' && ((r % 2) + (c % 2)) == 1) walls.add(new int[]{r, c});
            }
        }
        Collections.shuffle(walls, rnd);
        int extra = Math.max(1, height * width / 18);
        for (int i = 0; i < extra && i < walls.size(); i++) g[walls.get(i)[0]][walls.get(i)[1]] = '.';

        g[0][0] = 'S';
        g[height - 1][width - 1] = 'E';
        String[] rows = new String[height];
        for (int r = 0; r < height; r++) rows[r] = new String(g[r]);
        return rows;
    }
}