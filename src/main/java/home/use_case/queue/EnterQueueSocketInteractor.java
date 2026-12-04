package home.use_case.queue;

import home.socket.Client;
import server.Message;
import server.MessageType;

public class EnterQueueSocketInteractor implements EnterQueueSocketBoundary {
    private final Client client;

    public EnterQueueSocketInteractor(Client client) {
        this.client = client;
    }

    public void enterQueue() {
        client.sendMessage(new Message(MessageType.QUEUE));
    }
}
