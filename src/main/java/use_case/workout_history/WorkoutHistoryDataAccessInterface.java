package use_case.workout_history;

import entity.Workout;

import java.util.List;

public interface WorkoutHistoryDataAccessInterface {
    List<Workout> getAllWorkouts();

    // Added saveWorkout method for submit_workout use case in log_workout
    void saveWorkout(Workout workout);
}
