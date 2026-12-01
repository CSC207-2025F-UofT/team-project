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
//        ServerSocket serverSocket = new ServerSocket(5000);
//        Server server = new Server(serverSocket);
//        server.startServer();
        // Note: must run server separately
        Socket socket = new Socket("localhost", 5000);
        Client client = new Client(socket, "michael");
        client.listenForMessages();

        EnterQueueSocketInteractor socketInteractor = new EnterQueueSocketInteractor(client);

        EnterQueueInteractor interactor = new EnterQueueInteractor(socketInteractor);
        EnterQueueController controller = new EnterQueueController(interactor);


        controller.execute();
    }
}
