package home.tests;

import home.interface_adapter.queue.EnterQueueController;
import home.socket.Client;
import home.use_case.queue.EnterQueueInteractor;
import home.use_case.queue.EnterQueueSocketInteractor;
import server.Server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class EnterQueueTest {
    public static void main(String[] args) throws IOException {

        // Note: must run server separately either on its file or as a separate thread

        // Create two game instances
        EnterQueueController c1 = createGame();
        EnterQueueController c2 = createGame();

        // Queue for match, result should be two MATCH_FOUND printed
        c1.execute();
        c2.execute();
    }

    private static EnterQueueController createGame() throws IOException{
        Socket socket = new Socket("localhost", 5000);
        Client client = new Client(socket, "michael");

        client.listenForMessages();

        EnterQueueSocketInteractor socketInteractor = new EnterQueueSocketInteractor(client);

        EnterQueueInteractor interactor = new EnterQueueInteractor(socketInteractor);
        return new EnterQueueController(interactor);

    }
}
