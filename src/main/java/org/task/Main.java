package org.task;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

public class Main {

    private static final Logger logger = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) throws Exception {
        setupLogging();

        String inputPath = args.length > 0 ? args[0] : "src/main/resources/tests/valid_basic.txt";
        State start = readInput(inputPath);

        logger.info("Start state:\n" + start);

        logger.info("Solving...");
        List<int[]> solution = Solver.solve(start);

        printSolution(solution, start);
    }

    private static void setupLogging() {
        String levelName = System.getenv().getOrDefault("SOLVER_LOG_LEVEL", "INFO");
        Level level = Level.parse(levelName);

        Logger root = Logger.getLogger("");
        root.setLevel(level);
        for (Handler h : root.getHandlers()) {
            h.setLevel(level);
            h.setFormatter(new Formatter() {
                @Override
                public String format(LogRecord record) {
                    return record.getLevel() + ": " + record.getMessage() + System.lineSeparator();
                }
            });
        }
    }

    private static State readInput(String path) throws Exception {
        logger.info("Reading input from: " + path);

        try (Scanner sc = new Scanner(new File(path))) {

            if (!sc.hasNextInt()) throw new IllegalArgumentException("Input file must start with number of tubes");
            int n = sc.nextInt();

            if (!sc.hasNextInt()) throw new IllegalArgumentException("Number of colors must follow number of tubes");
            int k = sc.nextInt();
            sc.nextLine();

            if (n <= 0 || k <= 0)
                throw new IllegalArgumentException("Number of tubes and Number of colors must be positive integers");

            List<Tube> tubes = new ArrayList<>();
            Map<String, Integer> colorCount = new HashMap<>();

            for (int i = 0; i < n; i++) {
                if (!sc.hasNextLine())
                    throw new IllegalArgumentException("Not enough lines for tubes, expected " + n + " lines");

                String line = sc.nextLine().trim();
                if (line.isEmpty()) throw new IllegalArgumentException("Empty line at tube " + i);

                String[] parts = line.split("\\s+");
                if (parts.length != k)
                    throw new IllegalArgumentException("Line " + (i + 1) + " must have exactly " + k +
                            " elements (use '.' for empty slots)");

                List<String> drops = new ArrayList<>();

                for (String token : parts) {
                    if (token.equals(".")) continue;
                    drops.add(token);
                    colorCount.put(token, colorCount.getOrDefault(token, 0) + 1);
                }

                Collections.reverse(drops);
                tubes.add(new Tube(k, drops));
            }

            for (Map.Entry<String, Integer> e : colorCount.entrySet()) {
                int cnt = e.getValue();
                if (cnt % k != 0) {
                    throw new IllegalArgumentException("Invalid input: color " + e.getKey() + " has count " + cnt +
                            ", which is not a multiple of " + k);
                }
            }

            int totalCapacity = n * k;
            int totalFilledTubes = colorCount.values().stream().mapToInt(Integer::intValue).sum() / k;
            int emptyTubes = totalCapacity / k - totalFilledTubes;

            if (emptyTubes <= 0) {
                throw new IllegalArgumentException("No empty tubes");
            }

            logger.fine("Loaded color counts: " + colorCount);
            return new State(tubes);
        }
    }

    private static void printSolution(List<int[]> solution, State start) {
        if (solution == null) {
            logger.warning("No solution found");
            return;
        }

        logger.info("Solution found (moves):");
        State current = start.copy();

        for (int[] move : solution) {
            logger.info(move[0] + " -> " + move[1]);
            current.pour(move[0], move[1]);
        }

        logger.info("Final state:\n" + current);
    }
}
