/**
 * ES234317-Algorithm and Data Structures
 * Semester Ganjil, 2026/2027
 * Group Capstone Project
 * Group #8 (ARVIN)
 * 1 - 5026251010 - Vivin Setyowati (vivinst)
 * 2 - 5026251042 - Meyka Arin Naya Hanifah (meykaarin042)
 */

package maze;

import java.util.List;

public interface PathFinder {
    /** Both endpoints are open. Include both endpoints; empty means unreachable. */
    List<Cell> path(Maze maze, Cell from, Cell to);
}
