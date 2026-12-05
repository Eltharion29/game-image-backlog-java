package example;

public final class GameAssetBatchExample {
    private GameAssetBatchExample() { }

    public static void main(String[] args) throws Exception {
        String key = System.getenv("INFRAI_API_KEY");
        String queue = System.getenv().getOrDefault("INFRAI_QUEUE", "game-image-backlog");
        InfraiHttpClient client = new InfraiHttpClient(key);
        String payload = "{\"client_request_id\":\"spring-festival-001\",\"asset\":\"player-sword-17\",\"event\":\"spring-festival\"}";
        String published = client.post("/v1/queue/publish", "{\"queue\":\"" + queue + "\",\"payload\":" + payload + "}");
        int take = AssetBatchDecision.messagesToTake(1, 5);
        String consumed = client.post("/v1/queue/consume", "{\"queue\":\"" + queue + "\",\"max_messages\":" + take + "}");
        String resized = client.post("/v1/image/resize", "{\"image\":\"player-sword-17\",\"width\":1024,\"height\":1024,\"fit\":\"cover\",\"enlarge\":false,\"format\":\"webp\",\"store\":false}");
        System.out.println("spring-festival asset accepted for resize");
        System.out.println("publish=" + published);
        System.out.println("consume=" + consumed);
        System.out.println("resize=" + resized);
    }
}
