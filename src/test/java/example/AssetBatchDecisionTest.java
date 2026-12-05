package example;

public final class AssetBatchDecisionTest {
    public static void main(String[] args) {
        require(AssetBatchDecision.messagesToTake(12, 5) == 5, "large backlog is bounded");
        require(AssetBatchDecision.messagesToTake(3, 5) == 3, "small backlog drains");
        System.out.println("AssetBatchDecisionTest passed");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
