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
        this.storage = storage;
        this.choose = choose;
        this.state = storage.load();
    }

    public synchronized Companion getState() { return state; }

    public synchronized void rename(String name) throws IOException {
        Companion next = state.renamed(name);
        storage.save(next);
        state = next;
    }

    public synchronized String interact() {
        int count = state.getProgress() >= 6 ? 9 : state.getProgress() >= 3 ? 6 : 3;
        return LINES.get(choose.applyAsInt(count));
    }

    @Override
    public synchronized boolean completedSession(String sessionId) throws IOException {
        Companion next = state.completed(sessionId);
        if (next == state) {
            return false;
        }
        storage.save(next);
        state = next;
        return true;
    }

    public synchronized String stage() {
        int progress = state.getProgress();
        return progress >= 6 ? "Trusted Companion" : progress >= 3 ? "Study Buddy" : "New Friend";
    }
}
