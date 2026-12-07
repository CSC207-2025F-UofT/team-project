package networking.server;
import java.net.InetSocketAddress;

import networking.MessageRouter;
import networking.protocol.Message;
import networking.protocol.MessageCodec;
import networking.protocol.MessageType;
import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

public class GameServer extends WebSocketServer {
    private final MessageCodec codec = new MessageCodec();
    private final MessageRouter<WebSocket> lobbyRouter;
    private final RoomManager rooms;
    private final ScheduledExecutorService clocks =
            Executors.newSingleThreadScheduledExecutor(Thread.ofPlatform().daemon().factory());
    private final CountDownLatch started = new CountDownLatch(1);

    public GameServer(int port,  MessageRouter<WebSocket> lobbyRouter) {
        this(port, lobbyRouter, new RoomManager());
    }

    public GameServer(int port, MessageRouter<WebSocket> lobbyRouter, RoomManager rooms) {
        super(new InetSocketAddress(port));
        this.lobbyRouter = lobbyRouter;
        this.rooms = rooms;
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        System.out.println("Player connected");
    }

    @Override
    public void onMessage(WebSocket conn, String raw) {
        try {
            Message message = codec.decode(raw);
            if (message == null || message.type() == null) {
                throw new IllegalArgumentException("The message type is missing.");
            }
            if (lobbyRouter.hasListener(message.type())) {
                lobbyRouter.dispatch(conn, message);
            } else {
                GameRoom room = rooms.getGameRoom(conn);
                if (room == null || !room.getRouter().hasListener(message.type())) {
                    throw new IllegalArgumentException("This action is not available in the current match.");
                }
                room.getRouter().dispatch(conn, message);
            }
        } catch (RuntimeException exception) {
            GameRoom room = rooms.getGameRoom(conn);
            String reason = "The request was not accepted. " + exception.getMessage();
            if (room != null) room.reject(conn, reason);
            else if (conn.isOpen()) conn.send(codec.encode(MessageType.REQUEST_REJECTED, reason));
            System.err.println("Request error: " + exception.getMessage());
        }
    }

    @Override
    public void onClose(
            WebSocket conn, int code,
            String reason, boolean remote) {
        rooms.leave(conn);
        System.out.println("Player disconnected");
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        ex.printStackTrace();
    }

    @Override
    public void onStart() {
        clocks.scheduleAtFixedRate(rooms::tickClocks, 0, 200, TimeUnit.MILLISECONDS);
        started.countDown();
        System.out.println("Server started");
    }

    @Override
    public void stop(int timeout, String message) throws InterruptedException {
        clocks.shutdownNow();
        super.stop(timeout, message);
    }

    public boolean awaitStarted(long timeout, TimeUnit unit) throws InterruptedException {
        return started.await(timeout, unit);
    }
}
