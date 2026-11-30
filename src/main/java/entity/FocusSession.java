package entity;
import java.time.LocalDateTime;
import java.util.UUID;

public class FocusSession {

    private final String id;
    private final int durationSeconds;
    private final LocalDateTime completedAt;

    public FocusSession(int durationSeconds) {
        this(UUID.randomUUID().toString(),
                durationSeconds,
                LocalDateTime.now());
    }

    public FocusSession(String id, int durationSeconds, LocalDateTime completedAt) {

        this.id = id;
        this.durationSeconds = durationSeconds;
        this.completedAt = completedAt;
    }

    public String getId() {
        return id;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
}
