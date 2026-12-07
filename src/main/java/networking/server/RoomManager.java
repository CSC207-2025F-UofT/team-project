package networking.server;

import org.java_websocket.WebSocket;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.BiConsumer;
import networking.protocol.LobbyMessages;

/** Maps each connection to its own match; room creation stays in the application builder. */
public final class RoomManager {
    private final Map<String, GameRoom> rooms = new HashMap<>();
    private final Map<WebSocket, GameRoom> connections = new HashMap<>();

    private final Set<GameRoom> menuMatches = new HashSet<>();
    private final Map<String, WaitingRoom> waiting = new HashMap<>();

    public synchronized void host(WebSocket connection, String nickname) {
        String code;
        do {
            code = UUID.randomUUID().toString().substring(0, 6).toUpperCase(Locale.ROOT);
        } while (waiting.containsKey(code) || rooms.containsKey(code));
        waiting.put(code, new WaitingRoom(code, connection, nickname));
    }

    public synchronized void enter(WebSocket connection, LobbyMessages.Join request) {
        String code = request.code().toUpperCase(Locale.ROOT);
        WaitingRoom lobby = waiting.get(code);
        if (lobby != null) {
            lobby.join(connection, request.nickname());
        } else {
            GameRoom room = rooms.get(code);
            if (room == null) throw new IllegalArgumentException("The lobby code was not found.");
            var seat = room.getGame().getPlayers().stream()
                    .filter(player -> player.getName().equals(request.nickname())).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("This match has already started."));
            room.join(connection, seat);
            connections.put(connection, room);
        }
    }

    public synchronized void start(WebSocket connection, String code, BiConsumer<String, List<String>> createMatch) {
        WaitingRoom lobby = waiting.get(code);
        if (lobby == null || lobby.host != connection || lobby.seats.size() != 2) {
            throw new IllegalStateException("The host can start once both players are present.");
        }
        createMatch.accept(code, List.copyOf(lobby.seats.values()));
        menuMatches.add(rooms.get(code));
        waiting.remove(code);
        lobby.seats.keySet().forEach(seat -> join(seat, code));
    }

    public synchronized void tickClocks() {
        rooms.values().forEach(GameRoom::tickClock);
    }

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
        if (room != null) {
            room.leave(connection);
            if (!connections.containsValue(room) && menuMatches.remove(room)) rooms.values().remove(room);
            return;
        }
        var iterator = waiting.values().iterator();
        while (iterator.hasNext()) {
            var lobby = iterator.next();
            if (lobby.seats.remove(connection) != null) {
                if (lobby.host == connection) {
                    iterator.remove();
                    lobby.close();
                } else {
                    lobby.publishRoster();
                }
                return;
            }
        }
    }
}
