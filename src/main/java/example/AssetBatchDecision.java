package example;

public final class AssetBatchDecision {
    private AssetBatchDecision() { }

    public static int messagesToTake(int backlog, int maxMessages) {
        if (backlog < 0 || maxMessages <= 0) {
            throw new IllegalArgumentException("backlog must be non-negative and maxMessages must be positive");
        }
        return Math.min(backlog, maxMessages);
    }
}
