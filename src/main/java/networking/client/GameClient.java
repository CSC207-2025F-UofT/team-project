package networking.client;

import networking.MessageRouter;
import networking.protocol.Message;
import networking.protocol.MessageCodec;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import javax.swing.*;
import java.net.URI;
import java.util.function.Consumer;

public class GameClient extends WebSocketClient {
    private final MessageCodec codec = new MessageCodec();
    private final MessageRouter<Void> router;
    private volatile boolean retired;
    private Runnable connected = () -> { };
    private Consumer<String> unavailable = message -> { };

    public GameClient(URI serverUri, MessageRouter<Void> router) {
        super(serverUri);
        this.router = router;
    }

    public void setConnectionListeners(Runnable connected, Consumer<String> unavailable) {
        this.connected = connected;
        this.unavailable = unavailable;
    }

    /** A replacement menu session owns the screen from this point forward. */
    public void retire() {
        retired = true;
        close();
    }

    private void notifyUnavailable(String reason) {
        SwingUtilities.invokeLater(() -> {
            if (!retired) unavailable.accept(reason);
        });
    }

    @Override
    public void onOpen(ServerHandshake handshake) {
        System.out.println("Connected to server.");
        SwingUtilities.invokeLater(() -> {
            if (retired) close();
            else if (isOpen()) connected.run();
        });
    }

    @Override
    public void onMessage(String raw) {
        try {
            Message message = codec.decode(raw);
            SwingUtilities.invokeLater(() -> {
                try {
                    if (!retired && message != null && message.type() != null && router.hasListener(message.type())) {
                        router.dispatch(null, message);
                    }
                } catch (RuntimeException exception) {
                    unavailable.accept("Could not handle the server message.");
                }
            });
        } catch (RuntimeException exception) {
            notifyUnavailable("Could not read the server message.");
        }
    }

    @Override
    public void onClose(
            int code, String reason, boolean remote) {
        System.out.println("Disconnected (Goodbye World!)");
        notifyUnavailable("Disconnected from the server.");
    }

    @Override
    public void onError(Exception ex) {
        ex.printStackTrace();
        notifyUnavailable("Connection unavailable. Check the server address and try again.");
    }
}
