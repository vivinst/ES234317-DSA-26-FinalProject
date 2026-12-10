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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Breadth-first search over the maze graph. Every legal step costs one move, so the first time
 * BFS reaches a cell it has used the fewest possible moves to get there.
 *
 * <p>All search state is local to one call to {@link #path}, so earlier searches cannot affect
 * later ones.
 */
public final class BfsFinder implements PathFinder {
    @Override
    public List<Cell> path(Maze maze, Cell from, Cell to) {
        // Contract: both endpoints are open. Be defensive anyway: a blocked cell has no route.
        if (!maze.open(from) || !maze.open(to)) {
            return List.of();
        }

        // Discovery record and parent links in one map: a cell is "discovered" exactly when it
        // is a key. The start has no parent (null). HashMap allows a null value; this works
        // because Cell is a record, so equal coordinates are equal keys.
        Map<Cell, Cell> parent = new HashMap<>();
        ArrayDeque<Cell> frontier = new ArrayDeque<>();   // FIFO: add at the back, poll the front

        // Mark the start as discovered before the loop so a cycle can never re-add it.
        parent.put(from, null);
        frontier.add(from);

        while (!frontier.isEmpty()) {
            Cell current = frontier.poll();
            if (current.equals(to)) {
                return rebuild(parent, from, to);
            }
            for (Cell next : maze.neighbours(current)) {
                // Mark on FIRST discovery (not when removed), and never overwrite a parent.
                // Otherwise two cells in a loop could both enqueue the same neighbour.
                if (!parent.containsKey(next)) {
                    parent.put(next, current);
                    frontier.add(next);
                }
            }
        }
        return List.of();   // queue exhausted: the target cannot be reached
    }

    /** Follow parent links from the target back to the start, then reverse into walking order. */
    private static List<Cell> rebuild(Map<Cell, Cell> parent, Cell from, Cell to) {
        List<Cell> route = new ArrayList<>();
        for (Cell at = to; at != null; at = parent.get(at)) {
            route.add(at);
        }
        Collections.reverse(route);   // now route.get(0) is `from`
        return route;                 // equal endpoints give a one-cell list
    }
}