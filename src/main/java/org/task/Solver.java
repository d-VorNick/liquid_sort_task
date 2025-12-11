package org.task;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;

public class Solver {

    private static final Logger logger = Logger.getLogger(Solver.class.getName());
    private static final int MAX_DEPTH =
            Integer.parseInt(System.getenv().getOrDefault("SOLVER_MAX_DEPTH", "50"));

    public static List<int[]> solve(State start) {

        for (int depthLimit = 1; depthLimit <= MAX_DEPTH; depthLimit++) {
            logger.fine("Trying depthLimit = " + depthLimit);

            Set<String> visited = new HashSet<>();
            List<int[]> path = new ArrayList<>();

            if (dfs(start, visited, path, 0, depthLimit)) {
                logger.fine("Solution found at depthLimit = " + depthLimit);
                return path;
            }
        }
        return null;
    }

    private static boolean dfs(State current, Set<String> visited, List<int[]> path, int depth, int depthLimit) {

        if (depth > depthLimit) return false;

        String canonical = current.getCanonicalForm();
        if (!visited.add(canonical)) return false;

        if (current.isFinal()) return true;

        for (int i = 0; i < current.tubes.size(); i++) {
            for (int j = 0; j < current.tubes.size(); j++) {
                if (i == j) continue;

                Tube from = current.tubes.get(i);
                Tube to = current.tubes.get(j);

                if (from.isEmpty()) continue;
                if (to.isFull()) continue;
                if (!to.isEmpty() && !from.top().equals(to.top())) continue;

                State next = current.copy();
                next.pour(i, j);

                if (next.equals(current)) continue;

                path.add(new int[]{i, j});
                if (dfs(next, visited, path, depth + 1, depthLimit)) return true;
                path.remove(path.size() - 1);
            }
        }
        return false;
    }
}
