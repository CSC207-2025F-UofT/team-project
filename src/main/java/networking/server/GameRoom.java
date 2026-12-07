package networking.server;

import adapters.data.MatchSnapshot;
import entity.Game;
import entity.Player;
import entity.board.IllegalMoveException;
import networking.MessageRouter;
import networking.protocol.MessageCodec;
import networking.protocol.MessageType;
import org.java_websocket.WebSocket;
import org.java_websocket.exceptions.WebsocketNotConnectedException;
import usecase.castspell.CastInputBoundary;
import usecase.castspell.CastInputData;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.ToLongFunction;
import java.util.function.LongSupplier;

/** Owns connection routing for one game. All game actions use the same game lock. */
public final class GameRoom {
    @FunctionalInterface
    public interface SnapshotSource {
        MatchSnapshot snapshot(Player viewer, long revision, boolean ready);
    }

    private final Game game;
    private final SnapshotSource snapshots;
    private final Map<WebSocket, Player> players = new LinkedHashMap<>();
    private final MessageRouter<WebSocket> router = new MessageRouter<>();
    private final MessageCodec codec = new MessageCodec();
    private long revision;
    private final LongSupplier nanoTime;
    private final TurnClock clock = new TurnClock();
    private int publishedSeconds = -1;

    public GameRoom(Game game, SnapshotSource snapshots) {
        this(game, snapshots, System::nanoTime);
    }

    public GameRoom(Game game, SnapshotSource snapshots, LongSupplier nanoTime) {
        this.nanoTime = nanoTime;
        if (game.getPlayers().size() != 2) {
            throw new IllegalArgumentException("A match requires two players.");
        }
        this.game = game;
        this.snapshots = snapshots;
    }

    public Game getGame() { return game; }
    public MessageRouter<WebSocket> getRouter() { return router; }

    public void join(WebSocket connection) {
        synchronized (game) {
            Player seat = players.get(connection);
            if (seat == null) {
                seat = game.getPlayers().stream().filter(player -> !players.containsValue(player))
                        .findFirst().orElseThrow(() -> new IllegalArgumentException("This match is full."));
            }
            join(connection, seat);
        }
    }

    void join(WebSocket connection, Player seat) {
        synchronized (game) {
            if (players.get(connection) != seat) {
                if (players.containsValue(seat)) throw new IllegalArgumentException("This seat is already connected.");
                players.put(connection, seat);
                revision++;
                publishedSeconds = -1;
            }
            publishSnapshots();
        }
    }

    public void tickClock() {
        synchronized (game) {
            updateClock();
            if (clock.expired()) {
                game.endTurn();
                publishState();
            }
            int seconds = game.isGameOver() ? 0 : clock.seconds();
            if (publishedSeconds != seconds) {
                publishedSeconds = seconds;
                broadcast(codec.encode(MessageType.TURN_CLOCK, seconds));
            }
        }
    }

    private void updateClock() {
        clock.update(game.getCurrentPlayer(), ready() && game.getPendingCast() == null && !game.isGameOver(),
                nanoTime.getAsLong());
    }

    public void leave(WebSocket connection) {
        synchronized (game) {
            Player departed = players.remove(connection);
            if (departed != null) {
                revision++;
                broadcast(codec.encode(MessageType.PLAYER_DISCONNECTED, departed.getName() + " left the match."));
                publishSnapshots();
            }
        }
    }

    public void registerCast(CastInputBoundary input) {
        router.register(MessageType.CAST_SPELL, CastInputData.class, (connection, request) -> {
            synchronized (game) {
                Player player = players.get(connection);
                // This layer handles connection readiness and stale network messages.
                if (!accepts(connection, request.getRevision())) {
                    reject(connection, "The match changed. Please use the updated state.");
                    return;
                }
                // Identity comes from the connection's seat, not from the request name.
                input.execute(new CastInputData(player.getName(), request.getX(), request.getY(),
                        request.getSpellIndex(), request.getDirection(), revision));
                revision++;
                publishSnapshots();
            }
        });
    }

    /** Other use cases can register here to share the game lock and state publication. */
    public <T> void registerAction(MessageType type, Class<T> dataClass,
                                   ToLongFunction<T> requestRevision, BiConsumer<Player, T> action) {
        router.register(type, dataClass, (connection, request) -> {
            synchronized (game) {
                if (!accepts(connection, requestRevision.applyAsLong(request))) {
                    reject(connection, "The match changed. Please use the updated state.");
                    return;
                }
                try {
                    action.accept(players.get(connection), request);
                } catch (IllegalMoveException rejected) {
                    reject(connection, rejected.getMessage());
                    return;
                }
                publishState();
            }
        });
    }

    private boolean accepts(WebSocket connection, long requestRevision) {
        return ready() && players.containsKey(connection) && requestRevision == revision;
    }

    /** Call after an external use case changes this same game, under synchronized (game). */
    public void publishState() {
        synchronized (game) {
            revision++;
            publishSnapshots();
        }
    }

    public void reject(WebSocket connection, String reason) {
        synchronized (game) {
            send(connection, codec.encode(MessageType.REQUEST_REJECTED, reason));
            if (players.containsKey(connection)) sendSnapshot(connection, players.get(connection));
        }
    }

    /** Sends the cast intent to the opponent and the same authoritative receipt to the caster. */
    public void broadcast(String message) {
        synchronized (game) {
            for (WebSocket connection : players.keySet()) send(connection, message);
        }
    }

    /** Matches the room API while using the server-side socket for the canonical player. */
    public void sendToPlayer(Player player, String message) {
        synchronized (game) {
            players.forEach((connection, seat) -> {
                if (seat == player) send(connection, message);
            });
        }
    }

    private boolean ready() {
        return players.size() == 2 && players.keySet().stream().allMatch(WebSocket::isOpen);
    }

    private void publishSnapshots() {
        updateClock();
        players.forEach(this::sendSnapshot);
    }

    private void sendSnapshot(WebSocket connection, Player player) {
        send(connection, codec.encode(MessageType.MATCH_STATE, snapshots.snapshot(player, revision, ready())));
    }

    private void send(WebSocket connection, String message) {
        if (!connection.isOpen()) return;
        try {
            connection.send(message);
        } catch (WebsocketNotConnectedException ignored) {
            // The authoritative game remains saved; a reconnect receives a fresh snapshot.
        }
    }
}
