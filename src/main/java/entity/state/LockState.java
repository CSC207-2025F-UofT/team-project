package entity.state;

import java.util.Objects;
import java.util.Optional;

/** Saved progress for a lock, identified by its ID in the story template. */
public final class LockState {
    private final String lockId;
    private final boolean unlocked;
    private final Optional<TriviaState> trivia;

    public LockState(String lockId, boolean unlocked, Optional<TriviaState> trivia) {
        if (lockId == null || lockId.isBlank()) {
            throw new IllegalArgumentException("A lock ID is required");
        }
        this.lockId = lockId;
        this.unlocked = unlocked;
        this.trivia = Objects.requireNonNull(trivia, "trivia");
    }

    public String lockId() {
        return lockId;
    }

    public boolean unlocked() {
        return unlocked;
    }

    public Optional<TriviaState> trivia() {
        return trivia;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof LockState)) {
            return false;
        }
        LockState that = (LockState) other;
        return unlocked == that.unlocked && lockId.equals(that.lockId) && trivia.equals(that.trivia);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lockId, unlocked, trivia);
    }
}
