package entity;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/** A completed focus session; legacy records have no outstanding Luna reward. */
public class FocusSession {
    private final String id;
    private final int durationSeconds;
    private final LocalDateTime completedAt;
    private final boolean rewardEligible;

    public FocusSession(int durationSeconds) {
        this(durationSeconds, false);
    }

    public FocusSession(int durationSeconds, boolean rewardEligible) {
        this(UUID.randomUUID().toString(), durationSeconds, LocalDateTime.now(), rewardEligible);
    }

    public FocusSession(String id, int durationSeconds, LocalDateTime completedAt) {
        this(id, durationSeconds, completedAt, false);
    }

    public FocusSession(String id, int durationSeconds, LocalDateTime completedAt, boolean rewardEligible) {
        if (id == null || id.isBlank() || id.indexOf(',') >= 0 || id.indexOf('\n') >= 0 || id.indexOf('\r') >= 0
                || durationSeconds <= 0) {
            throw new IllegalArgumentException("Invalid focus session.");
        }
        this.id = id;
        this.durationSeconds = durationSeconds;
        this.completedAt = Objects.requireNonNull(completedAt);
        this.rewardEligible = rewardEligible;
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

    public boolean isRewardEligible() {
        return rewardEligible;
    }
}
