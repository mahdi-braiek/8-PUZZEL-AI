package src;

import java.util.*;

public class Solver {

    public enum Heuristic { MANHATTAN, HAMMING }

    public static class Result {
        public List<Node> path;
        public Statistics stats;
        public boolean solved;

        public Result(List<Node> path, Statistics stats, boolean solved) {
            this.path = path;
            this.stats = stats;
            this.solved = solved;
        }
    }

    public static Result solveAStar(Board initial, Heuristic heuristic) {
        Statistics stats = new Statistics("A* (" + heuristic.name() + ")");
        stats.start();

        PriorityQueue<Node> open = new PriorityQueue<>();
        Map<Integer, Integer> bestG = new HashMap<>();

        int h0 = heuristic == Heuristic.MANHATTAN ? initial.manhattan() : initial.hamming();
        Node startNode = new Node(initial, null, null, 0, h0);
        open.add(startNode);
        bestG.put(Arrays.hashCode(initial.getTiles()), 0);

        while (!open.isEmpty()) {
            stats.updateMemory(open.size());
            Node current = open.poll();
            stats.incrementNodes();

            if (current.board.isGoal()) {
                List<Node> path = reconstructPath(current);
                stats.stop(path.size() - 1);
                return new Result(path, stats, true);
            }

            int currentHash = Arrays.hashCode(current.board.getTiles());
            if (bestG.containsKey(currentHash) && bestG.get(currentHash) < current.g) {
                continue;
            }

            for (Board neighbor : current.board.getNeighbors()) {
                int newG = current.g + 1;
                int neighborHash = Arrays.hashCode(neighbor.getTiles());
                if (!bestG.containsKey(neighborHash) || bestG.get(neighborHash) > newG) {
                    bestG.put(neighborHash, newG);
                    int h = heuristic == Heuristic.MANHATTAN ? neighbor.manhattan() : neighbor.hamming();
                    String move = neighbor.getMoveFrom(current.board);
                    open.add(new Node(neighbor, current, move, newG, h));
                }
            }
        }
        stats.stop(0);
        return new Result(null, stats, false);
    }

    public static Result solveBFS(Board initial) {
        Statistics stats = new Statistics("BFS");
        stats.start();

        Queue<Node> queue = new LinkedList<>();
        Set<Integer> visited = new HashSet<>();

        Node startNode = new Node(initial, null, null, 0, 0);
        queue.add(startNode);
        visited.add(Arrays.hashCode(initial.getTiles()));

        while (!queue.isEmpty()) {
            stats.updateMemory(queue.size());
            Node current = queue.poll();
            stats.incrementNodes();

            if (current.board.isGoal()) {
                List<Node> path = reconstructPath(current);
                stats.stop(path.size() - 1);
                return new Result(path, stats, true);
            }

            for (Board neighbor : current.board.getNeighbors()) {
                int hash = Arrays.hashCode(neighbor.getTiles());
                if (!visited.contains(hash)) {
                    visited.add(hash);
                    String move = neighbor.getMoveFrom(current.board);
                    queue.add(new Node(neighbor, current, move, current.g + 1, 0));
                }
            }
        }
        stats.stop(0);
        return new Result(null, stats, false);
    }

    private static List<Node> reconstructPath(Node node) {
        List<Node> path = new ArrayList<>();
        while (node != null) {
            path.add(0, node);
            node = node.parent;
        }
        return path;
    }
}
