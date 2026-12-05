package use_case.companion;

import entity.Companion;
import java.io.IOException;
import java.util.List;
import java.util.function.IntUnaryOperator;

public final class CompanionService implements CompletedSessionInput {
    private static final List<String> LINES = List.of(
            "Hello, friend!", "Let's get started.", "I'm here with you.",
            "You're making progress.", "Keep going, study buddy!", "One step at a time.",
            "I believe in you.", "We've come a long way.", "You can do this!");
    private final CompanionStorage storage;
    private final IntUnaryOperator choose;
    private Companion state;

    public CompanionService(CompanionStorage storage, IntUnaryOperator choose) throws IOException {
        this(storage, choose, storage.load());
    }

    private CompanionService(CompanionStorage storage, IntUnaryOperator choose, Companion initial) {
        this.storage = storage;
        this.choose = choose;
        this.state = initial;
    }

    /** Keeps dialogue available but prevents overwriting inaccessible companion data. */
    public static CompanionService readOnly(IntUnaryOperator choose) {
        return new CompanionService(null, choose, Companion.initial());
    }

    public synchronized Companion getState() { return state; }

    public synchronized void setUserName(String name) throws IOException {
        Companion next = state.withUserName(name);
        commit(next);
    }

    public synchronized String interact() {
        int count = state.getProgress() >= 6 ? 9 : state.getProgress() >= 3 ? 6 : 3;
        int selection = choose.applyAsInt(count);
        String userName = state.getUserName();
        if (userName != null && selection == 0) {
            return "Hello, " + userName + "!";
        }
        if (userName != null && selection == 3) {
            return "Nice work, " + userName + ".";
        }
        return LINES.get(selection);
    }

    public synchronized String encouragement() {
        String userName = state.getUserName();
        return userName == null ? "Nice work!" : "Nice work, " + userName + ".";
    }

    @Override
    public synchronized boolean completedSession(String sessionId) throws IOException {
        Companion next = state.completed(sessionId);
        if (next == state) {
            return false;
        }
        commit(next);
        return true;
    }

    /** Replays only eligible IDs supplied by focus history; already processed IDs do not add points. */
    public synchronized int recoverRewards(List<String> sessionIds) throws IOException {
        Companion next = state;
        int recovered = 0;
        for (String id : sessionIds) {
            Companion updated = next.completed(id);
            if (updated != next) {
                next = updated;
                recovered++;
            }
        }
        if (recovered > 0) {
            commit(next);
        }
        return recovered;
    }

    private void commit(Companion next) throws IOException {
        if (storage == null) {
            throw new IOException("Luna's storage is read-only for this session.");
        }
        storage.save(next);
        state = next;
    }

    public synchronized String stage() {
        int progress = state.getProgress();
        return progress >= 6 ? "Trusted Companion" : progress >= 3 ? "Study Buddy" : "New Friend";
    }
}
