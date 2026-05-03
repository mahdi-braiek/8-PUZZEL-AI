package src;

public class Statistics {
    private long startTime;
    private long endTime;
    private int nodesExplored;
    private int maxMemory;
    private int solutionLength;
    private String algorithm;

    public Statistics(String algorithm) {
        this.algorithm = algorithm;
    }

    public void start() {
        startTime = System.currentTimeMillis();
        nodesExplored = 0;
        maxMemory = 0;
    }

    public void stop(int solutionLength) {
        endTime = System.currentTimeMillis();
        this.solutionLength = solutionLength;
    }

    public void incrementNodes() {
        nodesExplored++;
    }

    public void updateMemory(int currentQueue) {
        if (currentQueue > maxMemory) maxMemory = currentQueue;
    }

    public long getTimeMs() {
        return endTime - startTime;
    }

    public int getNodesExplored() {
        return nodesExplored;
    }

    public int getMaxMemory() {
        return maxMemory;
    }

    public int getSolutionLength() {
        return solutionLength;
    }

    public String getAlgorithm() {
        return algorithm;
    }

    @Override
    public String toString() {
        return String.format(
            "[%s] Time: %d ms | Nodes: %d | Max Queue: %d | Solution: %d steps",
            algorithm, getTimeMs(), nodesExplored, maxMemory, solutionLength
        );
    }
}
