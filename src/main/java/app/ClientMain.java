package app;

import javax.swing.SwingUtilities;
import java.net.URI;

public class ClientMain {
    public static void main(String[] args) {
        URI address = URI.create(args.length > 0 ? args[0] : "ws://localhost:8080");
        String roomCode = args.length > 1 ? args[1] : "MAIN";
        SwingUtilities.invokeLater(() -> new ClientAppBuilder().showWindow(address, roomCode));
    }

}
