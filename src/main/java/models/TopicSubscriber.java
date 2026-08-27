package models;

import java.util.concurrent.atomic.AtomicLong;

public class TopicSubscriber {
    private final ISubscriber subscriber;
    private final AtomicLong offset;

    public TopicSubscriber(ISubscriber subscriber) {
        this.subscriber = subscriber;
        this.offset = new AtomicLong(0);
    }

    public ISubscriber getSubscriber() {
        return subscriber;
    }

    public AtomicLong getOffset() {
        return offset;
    }
}
