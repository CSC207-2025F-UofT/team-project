package entity;

import java.time.LocalDateTime;
import java.util.*;

public final class Exercise {
    // these entities are immutable due to the final attributes; may require changes later.
    private final String name;
    private final LocalDateTime loggedAt;
    private final int sets;
    private final double repsOrTime;
    private final double weightOrPace;

    public Exercise(String name, LocalDateTime loggedAt, int sets, double repsOrTime, double weightOrPace) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Exercise name must not be blank");
        }
        if (loggedAt == null) {
            throw new IllegalArgumentException("Exercise loggedAt must not be null");
        }
        if (sets < 0 || repsOrTime < 0 || weightOrPace < 0) {
            throw new IllegalArgumentException("Exercise sets, reps/time and weight/pace must be non-negative");
        }
        this.name = name;
        this.loggedAt = loggedAt;
        this.sets = sets;
        this.repsOrTime = repsOrTime;
        this.weightOrPace = weightOrPace;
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
    public double getRepsOrTime() {
        return repsOrTime;
    }
    public double getWeightOrPace() {
        return weightOrPace;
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
                && Double.compare(repsOrTime, that.repsOrTime) == 0
                && Double.compare(weightOrPace, that.weightOrPace) == 0
                && name.equals(that.name)
                && loggedAt.equals(that.loggedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, loggedAt, sets, repsOrTime, weightOrPace);
    }

    @Override
    public String toString() {
        return "Exercise{name='" + name + "', loggedAt=" + loggedAt + ", sets=" + sets
                + ", repsOrTime=" + repsOrTime + ", weightOrPace=" + weightOrPace + '}';
    }
}
