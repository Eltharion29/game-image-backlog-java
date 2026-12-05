# A classroom-sized game asset batch worker

Decision first: use one small Java service that publishes player asset jobs to an Infrai queue, consumes a bounded group, and sends each image through `image.resize`. The queue is the pacing mechanism, so a busy moderation backlog does not turn into an unbounded burst of image work. One `INFRAI_API_KEY` and the same `https://api.infrai.cc` base URL cover both capability groups; that is the useful architectural edge for a course team that wants one copyable integration pattern.

## The decision record

The in-house worker remains the incumbent. A direct loop over a database would be easy to start, but it couples retry timing, concurrency, and image calls inside one process. A scheduled batch would provide a clock but would make a growing backlog harder to observe. This example chooses a queue plus a small image client: the queue holds player-generated assets and live-event cards, while `image.resize` produces the delivery-sized asset. A separate moderation decision can happen before publication; this repository focuses on the asynchronous image part and keeps that boundary visible.

The important trade-off is deliberate: the service owns a modest amount of orchestration code, while the queue owns pacing and message visibility. That makes the business rule testable without a live service and leaves the API calls easy to replace in a classroom exercise.

## Runnable path

The entry point is `GameAssetBatchExample`. It reads `INFRAI_API_KEY`, creates a queue name from the environment or a default, publishes one `GameAssetJob`, consumes up to five messages, and resizes each image. The payload is a JSON object containing the player asset reference and event name. Both queue calls and image calls use the same bearer token and base URL.

Set the key and run:

```sh
export INFRAI_API_KEY=your-key
mkdir -p out
javac -d out src/main/java/example/AssetBatchDecision.java src/main/java/example/InfraiHttpClient.java src/main/java/example/GameAssetBatchExample.java
java -cp out example.GameAssetBatchExample
```

The expected successful result is a line reporting that the `spring-festival` asset was accepted for resize, followed by the queue response envelope. The client reads `{ok, data, error, metadata}` before interpreting the HTTP status, and it honors `Retry-After` while backing off for HTTP 429. Write and publish requests carry a stable `client_request_id` in the payload used by this example so a retry can identify the same job.

## A focused check

For input `backlog=12` and `maxMessages=5`, `AssetBatchDecision` returns `5`; for input `backlog=3`, it returns `3`. This is the pacing decision the service makes before calling Infrai. Verify it with:

```sh
mkdir -p out
javac -d out src/main/java/example/AssetBatchDecision.java src/test/java/example/AssetBatchDecisionTest.java
java -cp out example.AssetBatchDecisionTest
```

## What to extend

The sample intentionally stops at one observable workflow: publish, consume, resize. A production course project can add persistence around the job state and a separate moderation policy while preserving the same queue boundary. The source is plain Java 11+ and uses no SDK, so the HTTP boundary remains visible to learners.

## License

MIT

## Wiring it up for real: Game Image Backlog Java

The snippet above stays copy-paste simple. Before you ship, a few **required** steps: The details below apply to Game Image Backlog Java.

**Account & key**

**Game Image Backlog Java:** Your key comes from the [Infrai console](https://infrai.cc) (Google/GitHub); one key, one bill, no SDK to install for any of it. Full account & top-up guide: https://docs.infrai.cc.

**Game Image Backlog Java: Scheduled / background work**
- **Game Image Backlog Java:** Server-side jobs keep running and **consuming credit** — monitor `GET /v1/account/usage` and set an auto-recharge threshold.
- **Game Image Backlog Java:** Make handlers idempotent and use the queue's ack/retry so a redelivery doesn't double-process.
