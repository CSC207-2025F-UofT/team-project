package networking.server;

import entity.Player;
import java.time.Duration;

/** Keeps the unused part of the turn when a reaction or disconnect pauses play. */
final class TurnClock {
    static final int TURN_SECONDS = 120;
    private static final long BUDGET = Duration.ofSeconds(TURN_SECONDS).toNanos();
    private Player owner;
    private long remaining = BUDGET;
    private long updated;
    private boolean running;

    void update(Player current, boolean active, long now) {
        if (owner != current) {
            owner = current;
            remaining = BUDGET;
        } else if (running) {
            remaining = Math.max(0, remaining - (now - updated));
        }
        running = active;
        updated = now;
    }

    int seconds() {
        return (int) Math.ceilDiv(remaining, 1_000_000_000L);
    }

    boolean expired() {
        return running && remaining == 0;
    }
}
