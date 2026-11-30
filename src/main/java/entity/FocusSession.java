package entity;
import java.time.LocalDateTime;
import java.util.UUID;

public class FocusSession {

    private final String id;
    private final int durationSeconds;
    private final LocalDateTime completedAt;

    public FocusSession(int durationSeconds) {

        this.id = UUID.randomUUID().toString();
        this.durationSeconds = durationSeconds;
        this.completedAt = LocalDateTime.now();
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
