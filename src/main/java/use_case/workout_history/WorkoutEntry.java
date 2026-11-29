package use_case.workout_history;

import java.time.LocalDateTime;
import java.util.*;

public final class WorkoutEntry {
    private final String name;
    private final LocalDateTime date;
    private final List<ExerciseEntry> exercises;

    public WorkoutEntry(String name, LocalDateTime date, List<ExerciseEntry> exercises) {
        this.name = Objects.requireNonNull(name, "name");
        this.date = Objects.requireNonNull(date, "date");
        this.exercises = List.copyOf(Objects.requireNonNull(exercises, "exercises"));
    }

    public String getName() { return name; }
    public LocalDateTime getDate() { return date; }
    public List<ExerciseEntry> getExercises() { return exercises; }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof WorkoutEntry)) {
            return false;
        }
        WorkoutEntry that = (WorkoutEntry) o;
        return name.equals(that.name) && date.equals(that.date) && exercises.equals(that.exercises);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, date, exercises);
    }

    @Override
    public String toString() {
        return "WorkoutEntry{name='" + name + "', date=" + date + ", exercises=" + exercises + '}';
    }
}
