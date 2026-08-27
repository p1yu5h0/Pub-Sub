package models;

public class SlowConsumer implements ISubscriber{

    private final String id;
    private final int processingTimeMs;

    public SlowConsumer(String id, int processingTimeMs) {
        this.id = id;
        this.processingTimeMs = processingTimeMs;
    }
    @Override
    public String getId() {
        return id;
    }

    @Override
    public void consume(Message message) {
        try{
            Thread.sleep(processingTimeMs);
            System.out.println("Consumer [" + id + "] finished processing: " + message.getPayload());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
