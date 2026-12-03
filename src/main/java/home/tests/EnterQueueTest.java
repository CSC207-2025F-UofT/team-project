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
        Socket socket = new Socket("localhost", 5000);
        Client client = new Client(socket, "michael");
        client.listenForMessages();

        EnterQueueSocketInteractor socketInteractor = new EnterQueueSocketInteractor(client);

        EnterQueueInteractor interactor = new EnterQueueInteractor(socketInteractor);
        EnterQueueController controller = new EnterQueueController(interactor);


        controller.execute();
    }
}
