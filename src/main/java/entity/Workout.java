package entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public final class Workout {
    // these entities are immutable due to the final attributes; may require changes later.
    private final String name;
    private final LocalDateTime loggedAt;
    private final List<Exercise> exercises;
    private static final DateTimeFormatter DEFAULT_NAME_FORMATTER =
            DateTimeFormatter.ofPattern("MMM d, yyyy HH:mm", Locale.ENGLISH);

    public Workout(String name, LocalDateTime loggedAt, List<Exercise> exercises) {
        if (loggedAt == null) {
            throw new IllegalArgumentException("Workout loggedAt must not be null");
        }
        if (exercises == null) {
            throw new IllegalArgumentException("Workout exercises must not be null");
        }
        if (name == null || name.isBlank()) {
            this.name = loggedAt.format(DEFAULT_NAME_FORMATTER);
        } else {
            this.name = name;
        }
        this.loggedAt = loggedAt;
        this.exercises = List.copyOf(exercises);
    }

    public String getName() {
        return name;
    }
    public LocalDateTime getLoggedAt() {
        return loggedAt;
    }
    public List<Exercise> getExercises() { return exercises; }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Workout)) {
            return false;
        }
        Workout that = (Workout) o;
        return name.equals(that.name) && loggedAt.equals(that.loggedAt) && exercises.equals(that.exercises);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, loggedAt, exercises);
    }

    @Override
    public String toString() {
        return "Workout{name='" + name + "', loggedAt=" + loggedAt + ", exercises=" + exercises + '}';
    }
}
