package models;

import java.util.UUID;

public class Message {
    private final String id;
    private final String payload;
    private final long timeStamp;

    public Message(String payload) {
        this.id = UUID.randomUUID().toString();
        this.payload = payload;
        this.timeStamp = System.currentTimeMillis();
    }

    public String getId() {
        return id;
    }

    public String getPayload() {
        return payload;
    }

    public long getTimeStamp() {
        return timeStamp;
    }
}
