import engine.MessageBroker;
import engine.Topic;
import models.Message;
import models.SlowConsumer;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        // --- SETUP ---
        MessageBroker broker = new MessageBroker(10);
        Topic logsTopic = broker.createTopic("T1", "System-Logs");

        System.out.println("=== SCENARIO 1: Subscribe Fast & Slow Consumers ===");
        SlowConsumer fastConsumer = new SlowConsumer("Fast-Worker", 10);
        SlowConsumer slowConsumer = new SlowConsumer("Sluggish-Worker", 1000);

        broker.subscribe(fastConsumer, logsTopic);
        broker.subscribe(slowConsumer, logsTopic);
        System.out.println();

        // ---------------------------------------------------------
        // SCENARIO 2: Single Publisher (Decoupled Delivery)
        // ---------------------------------------------------------
        System.out.println("=== SCENARIO 2: Publishing Initial Messages ===");
        broker.publish(logsTopic, new Message("INIT: System Booting"));
        broker.publish(logsTopic, new Message("INFO: Cache Warmed Up"));
        System.out.println("--- Main thread finished publishing instantly! ---\n");

        // Wait 3 seconds to let the sluggish worker process the initial queue
        Thread.sleep(3000);

        // ---------------------------------------------------------
        // SCENARIO 3: Concurrent Publishers (Thread Safety)
        // ---------------------------------------------------------
        System.out.println("\n=== SCENARIO 3: Concurrent Publishers ===");
        Runnable publisherTask = () -> {
            for (int i = 1; i <= 2; i++) {
                broker.publish(logsTopic, new Message("Event from " + Thread.currentThread().getName() + " - MSG " + i));
            }
        };

        Thread pub1 = new Thread(publisherTask, "Thread-A");
        Thread pub2 = new Thread(publisherTask, "Thread-B");

        pub1.start();
        pub2.start();

        pub1.join();
        pub2.join();
        System.out.println("--- Concurrent publishing complete! ---\n");

        // Wait 4 seconds to let the sluggish worker catch up again
        Thread.sleep(4000);

        // ---------------------------------------------------------
        // SCENARIO 4: Offset Replay (Late Subscriber)
        // ---------------------------------------------------------
        System.out.println("\n=== SCENARIO 4: Offset Replay for Late Joiner ===");
        // Because TopicSubscriber initializes the AtomicLong offset at 0,
        // a late subscriber will automatically replay the entire historical log!
        SlowConsumer lateConsumer = new SlowConsumer("Late-Joiner", 50);
        broker.subscribe(lateConsumer, logsTopic);

        // Keep JVM alive so the late joiner can finish reading historical data
        Thread.sleep(3000);
        System.out.println("\n=== SYSTEM SHUTDOWN ===");
        System.exit(0);
    }
}