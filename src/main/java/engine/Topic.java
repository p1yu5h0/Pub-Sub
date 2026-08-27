package engine;

import models.Message;
import models.TopicSubscriber;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Topic {
    private final String topicId;
    private final String topicName;
    private final List<Message> messages;
    private final List<TopicSubscriber> subscribers;

    public Topic(String topicId, String topicName){
        this.topicId = topicId;
        this.topicName = topicName;
        this.messages = new CopyOnWriteArrayList<>();
        this.subscribers = new CopyOnWriteArrayList<>();
        // CopyOnWriteArrayList prevents ConcurrentModificationExceptions
        // when iterating through subscribers while new ones are joining.
    }

    public void addMessage(Message message){
        messages.add(message);
        // Wake up any sleeping worker threads now that a new message arrived
        for(TopicSubscriber subscriber : subscribers){
            synchronized (subscriber){
                subscriber.notify();
            }
        }
    }

    public void addSubscriber(TopicSubscriber subscriber){
        subscribers.add(subscriber);
    }

    public String getTopicId() {
        return topicId;
    }

    public String getTopicName() {
        return topicName;
    }

    public List<Message> getMessages() {
        return messages;
    }

    public List<TopicSubscriber> getSubscribers() {
        return subscribers;
    }
}
