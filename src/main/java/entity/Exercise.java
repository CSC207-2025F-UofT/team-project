package entity;

import java.time.LocalDateTime;
import java.util.*;

public final class Exercise {
    // these entities are immutable due to the final attributes; may require changes later.
    private final String name;
    private final LocalDateTime loggedAt;
    private final int sets;
    private final double repsOrDistance;
    private final double weightOrTime;

    public Exercise(String name, LocalDateTime loggedAt, int sets, double repsOrDistance, double weightOrTime) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Exercise name must not be blank");
        }
        if (loggedAt == null) {
            throw new IllegalArgumentException("Exercise loggedAt must not be null");
        }
        if (sets < 0 || repsOrDistance < 0 || weightOrTime < 0) {
            throw new IllegalArgumentException("Exercise sets, reps/time and weight/pace must be non-negative");
        }
        this.name = name;
        this.loggedAt = loggedAt;
        this.sets = sets;
        this.repsOrDistance = repsOrDistance;
        this.weightOrTime = weightOrTime;
    }

    public String getName() {
        return name;
    }
    public LocalDateTime getLoggedAt() {
        return loggedAt;
    }
    public int getSets() {
        return sets;
    }
    public double getRepsOrDistance() {
        return repsOrDistance;
    }
    public double getWeightOrTime() {
        return weightOrTime;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Exercise)) {
            return false;
        }
        Exercise that = (Exercise) o;
        return sets == that.sets
                && Double.compare(repsOrDistance, that.repsOrDistance) == 0
                && Double.compare(weightOrTime, that.weightOrTime) == 0
                && name.equals(that.name)
                && loggedAt.equals(that.loggedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, loggedAt, sets, repsOrDistance, weightOrTime);
    }

    @Override
    public String toString() {
        return "Exercise{name='" + name + "', loggedAt=" + loggedAt + ", sets=" + sets
                + ", repsOrTime=" + repsOrDistance + ", weightOrPace=" + weightOrTime + '}';
    }
}
