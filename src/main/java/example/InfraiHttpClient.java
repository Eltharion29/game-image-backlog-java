package example;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public final class InfraiHttpClient {
    private static final String BASE_URL = "https://api.infrai.cc";
    private final String key;
    private final HttpClient http;

    public InfraiHttpClient(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("INFRAI_API_KEY is required");
        }
        this.key = key;
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build();
    }

    public String post(String path, String body) throws IOException, InterruptedException {
        for (int attempt = 0; attempt < 4; attempt++) {
            HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + path))
                    .timeout(Duration.ofSeconds(45))
                    .header("Authorization", "Bearer " + key)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            String envelope = response.body();
            if (envelope.contains("\"ok\":false")) {
                throw new IOException("Infrai request rejected: " + envelope);
            }
            if (response.statusCode() == 429 && attempt < 3) {
                Thread.sleep(retryDelay(response, attempt));
                continue;
            }
            if (response.statusCode() >= 500) {
                throw new IOException("Infrai server response: " + response.statusCode());
            }
            return envelope;
        }
        throw new IOException("Infrai request did not complete");
    }

    private static long retryDelay(HttpResponse<String> response, int attempt) {
        return response.headers().firstValue("Retry-After")
                .map(value -> parseSeconds(value, attempt))
                .orElse(250L * (1L << attempt));
    }

    private static long parseSeconds(String value, int attempt) {
        try {
            return Math.max(100L, Long.parseLong(value.trim()) * 1000L);
        } catch (NumberFormatException ignored) {
            return 250L * (1L << attempt);
        }
    }
}
