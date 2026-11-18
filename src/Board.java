package src;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class Board {
    private int[] tiles;
    public static final int SIZE = 3;
    public static final int[] GOAL = {1, 2, 3, 4, 5, 6, 7, 8, 0};

    public Board(int[] tiles) {
        if (tiles == null || tiles.length != SIZE * SIZE) {
            throw new IllegalArgumentException("A puzzle must contain exactly 9 tiles.");
        }
        boolean[] seen = new boolean[SIZE * SIZE];
        for (int tile : tiles) {
            if (tile < 0 || tile >= seen.length || seen[tile]) {
                throw new IllegalArgumentException("Tiles must contain each value from 0 to 8 exactly once.");
            }
            seen[tile] = true;
        }
        this.tiles = Arrays.copyOf(tiles, tiles.length);
    }

    public Board(Board other) {
        this.tiles = Arrays.copyOf(other.tiles, other.tiles.length);
    }

    public int[] getTiles() {
        return Arrays.copyOf(tiles, tiles.length);
    }

    public int getTile(int index) {
        return tiles[index];
    }

    public int findBlank() {
        for (int i = 0; i < tiles.length; i++) {
            if (tiles[i] == 0) return i;
        }
        return -1;
    }

    public boolean isGoal() {
        return Arrays.equals(tiles, GOAL);
    }

    public List<Board> getNeighbors() {
        List<Board> neighbors = new ArrayList<>();
        int blank = findBlank();
        int row = blank / SIZE;
        int col = blank % SIZE;

      
        if (row > 0) neighbors.add(swap(blank, blank - SIZE));
        
        if (row < SIZE - 1) neighbors.add(swap(blank, blank + SIZE));
        
        if (col > 0) neighbors.add(swap(blank, blank - 1));
        
        if (col < SIZE - 1) neighbors.add(swap(blank, blank + 1));

        return neighbors;
    }

    public String getMoveFrom(Board parent) {
        int blankHere = findBlank();
        int blankParent = parent.findBlank();
        int diff = blankHere - blankParent;
        if (diff == -SIZE) return "UP";
        if (diff == SIZE)  return "DOWN";
        if (diff == -1)    return "LEFT";
        if (diff == 1)     return "RIGHT";
        return "?";
    }

    private Board swap(int i, int j) {
        int[] newTiles = Arrays.copyOf(tiles, tiles.length);
        int tmp = newTiles[i];
        newTiles[i] = newTiles[j];
        newTiles[j] = tmp;
        return new Board(newTiles);
    }

    public int manhattan() {
        int dist = 0;
        for (int i = 0; i < tiles.length; i++) {
            int val = tiles[i];
            if (val == 0) continue;
            int goalIndex = val - 1;
            int curRow = i / SIZE, curCol = i % SIZE;
            int goalRow = goalIndex / SIZE, goalCol = goalIndex % SIZE;
            dist += Math.abs(curRow - goalRow) + Math.abs(curCol - goalCol);
        }
        return dist;
    }

    public int hamming() {
        int count = 0;
        for (int i = 0; i < tiles.length; i++) {
            if (tiles[i] != 0 && tiles[i] != GOAL[i]) count++;
        }
        return count;
    }

    public boolean isSolvable() {
        int inversions = 0;
        for (int i = 0; i < tiles.length - 1; i++) {
            for (int j = i + 1; j < tiles.length; j++) {
                if (tiles[i] != 0 && tiles[j] != 0 && tiles[i] > tiles[j]) {
                    inversions++;
                }
            }
        }
        return inversions % 2 == 0;
    }

    public static Board randomSolvable() {
        int[] arr = {1, 2, 3, 4, 5, 6, 7, 8, 0};
        Random rng = new Random();
        Board b;
        do {
            for (int i = arr.length - 1; i > 0; i--) {
                int j = rng.nextInt(i + 1);
                int tmp = arr[i]; arr[i] = arr[j]; arr[j] = tmp;
            }
            b = new Board(arr);
        } while (!b.isSolvable());
        return b;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Board)) return false;
        return Arrays.equals(tiles, ((Board) o).tiles);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(tiles);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < tiles.length; i++) {
            sb.append(tiles[i] == 0 ? " " : tiles[i]);
            if ((i + 1) % SIZE == 0) sb.append("\n");
            else sb.append(" ");
        }
        return sb.toString();
    }
}
