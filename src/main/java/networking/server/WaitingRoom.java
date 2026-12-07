package networking.server;

import networking.protocol.LobbyMessages;
import networking.protocol.MessageCodec;
import networking.protocol.MessageType;
import org.java_websocket.WebSocket;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class WaitingRoom {
    final String code;
    final WebSocket host;
    final Map<WebSocket, String> seats = new LinkedHashMap<>();
    private final MessageCodec codec = new MessageCodec();

    WaitingRoom(String code, WebSocket host, String name) {
        this.code = code;
        this.host = host;
        join(host, name);
    }

    void join(WebSocket connection, String name) {
        if (seats.size() == 2) throw new IllegalArgumentException("This lobby is full.");
        if (seats.containsValue(name)) throw new IllegalArgumentException("Choose a different nickname from the host.");
        seats.put(connection, name);
        publishRoster();
    }

    void publishRoster() {
        var names = List.copyOf(seats.values());
        seats.keySet().forEach(connection -> {
            if (connection.isOpen()) connection.send(codec.encode(MessageType.LOBBY_STATE,
                    new LobbyMessages.Roster(code, names, connection == host)));
        });
    }

    void close() {
        for (var connection : seats.keySet()) {
            if (connection.isOpen()) connection.send(codec.encode(MessageType.LOBBY_CLOSED, "The host left the lobby."));
        }
    }
}
