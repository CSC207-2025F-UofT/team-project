package use_case.log_workout;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

public class WorkoutData {

    private final String name;
    private final LocalDateTime loggedAt;
    private final List<ExerciseData> exercises;

    public WorkoutData(
            String name,
            LocalDateTime loggedAt,
            List<ExerciseData> exercises) {
        this.name = name;
        this.loggedAt = loggedAt;
        this.exercises = new ArrayList<>(exercises);
    }

    public String getName() {
        return name;
    }

    public LocalDateTime getLoggedAt() {
        return loggedAt;
    }

    public List<ExerciseData> getExercises() {
        return new ArrayList<>(exercises);
    }
}