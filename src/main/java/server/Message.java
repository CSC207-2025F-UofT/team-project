package server;

public class Message {
    private final MessageType type;
    private final String payload;

    public Message(MessageType type) {
        this.type = type;
        this.payload = "";
    }

    public Message(MessageType type, String payload) {
        this.type = type;
        this.payload = payload;
    }

    public MessageType getType() {
        return type;
    }

    public String getPayload() {
        return payload;
    }
}
