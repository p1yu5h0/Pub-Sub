package dispatch;

import engine.Topic;
import models.Message;
import models.TopicSubscriber;

public class SubscriberWorker implements Runnable {
    private final Topic topic;
    private final TopicSubscriber topicSubscriber;

    public SubscriberWorker(Topic topic, TopicSubscriber topicSubscriber) {
        this.topic = topic;
        this.topicSubscriber = topicSubscriber;
    }

    @Override
    public void run() {
        while(true){
            int currentOffset = (int) topicSubscriber.getOffset().get();
            Message messageToConsume = null;

            synchronized (topicSubscriber) {
                while(currentOffset >= topic.getMessages().size()){
                    try {
                        topicSubscriber.wait(); // Sleep until the Topic wakes us up
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return; // Exit gracefully if the system shuts down
                    }
                    currentOffset = (int) topicSubscriber.getOffset().get();
                }
                // Fetch the message quickly while synchronized
                messageToConsume = topic.getMessages().get(currentOffset);
            }
            // CRITICAL: Consume the message OUTSIDE the synchronized block!
            // This ensures slow consumption does not block other threads.
            topicSubscriber.getSubscriber().consume(messageToConsume);

            // Atomically increment the offset
            topicSubscriber.getOffset().compareAndSet(currentOffset, currentOffset + 1);
        }
    }
}
