package app;

import javax.swing.SwingUtilities;
import java.net.URI;

public class ClientMain {
    public static void main(String[] args) {
        URI address = URI.create(args.length > 0 ? args[0] : "ws://localhost:8080");
        SwingUtilities.invokeLater(() -> {
            if (args.length > 1) new ClientAppBuilder().showWindow(address, args[1]);
            else ClientMenus.showWindow(address);
        });
    }

}
