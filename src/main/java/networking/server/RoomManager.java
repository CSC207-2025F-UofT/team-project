package networking.server;

import org.java_websocket.WebSocket;

import java.util.HashMap;
import java.util.Map;

/** Maps each connection to its own match; room creation stays in the application builder. */
public final class RoomManager {
    private final Map<String, GameRoom> rooms = new HashMap<>();
    private final Map<WebSocket, GameRoom> connections = new HashMap<>();

    public synchronized void addRoom(String code, GameRoom room) {
        if (rooms.putIfAbsent(code, room) != null) {
            throw new IllegalArgumentException("The room code is already in use.");
        }
    }

    public synchronized GameRoom getGameRoom(String code) { return rooms.get(code); }
    public synchronized GameRoom getGameRoom(WebSocket connection) { return connections.get(connection); }

    public synchronized void join(WebSocket connection, String code) {
        GameRoom room = rooms.get(code);
        if (room == null) throw new IllegalArgumentException("The match code was not found.");
        GameRoom current = connections.get(connection);
        if (current != null && current != room) {
            throw new IllegalArgumentException("Leave the current match before joining another one.");
        }
        room.join(connection);
        connections.put(connection, room);
    }

    public synchronized void leave(WebSocket connection) {
        GameRoom room = connections.remove(connection);
        if (room != null) room.leave(connection);
    }
}
