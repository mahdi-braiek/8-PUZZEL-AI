package src;

public class Node implements Comparable<Node> {
    public Board board;
    public Node parent;
    public String move;
    public int g; 
    public int h; 
    public int f; 

    public Node(Board board, Node parent, String move, int g, int h) {
        this.board = board;
        this.parent = parent;
        this.move = move;
        this.g = g;
        this.h = h;
        this.f = g + h;
    }

    @Override
    public int compareTo(Node other) {
        int byCost = Integer.compare(this.f, other.f);
        if (byCost != 0) return byCost;
        return Integer.compare(this.h, other.h);
    }
}
