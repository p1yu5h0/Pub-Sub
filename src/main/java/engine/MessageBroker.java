package engine;

import dispatch.SubscriberWorker;
import models.ISubscriber;
import models.Message;
import models.TopicSubscriber;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MessageBroker {
    private final Map<String, Topic> topicRegistory;
    private final ExecutorService workerPool;

    public MessageBroker(int poolSize) {
        this.topicRegistory = new ConcurrentHashMap<>();
        this.workerPool = Executors.newFixedThreadPool(poolSize);
    }

    public Topic createTopic(String topicId, String topicName) {
        Topic topic = new Topic(topicId, topicName);
        topicRegistory.put(topicId, topic);
        return topic;
    }

    public void subscribe(ISubscriber subscriber, Topic topic) {
        TopicSubscriber topicSubscriber = new TopicSubscriber(subscriber);
        topic.addSubscriber(topicSubscriber);

        // Submit the infinite wait/notify loop to a background thread
        workerPool.submit(new SubscriberWorker(topic, topicSubscriber));
        System.out.println(subscriber.getId() + " subscribed to " + topic.getTopicName());
    }

    public void publish(Topic topic, Message message) {
        topic.addMessage(message);
    }
}
