package use_case.workout_history;

import entity.Workout;
import java.util.List;

/**
 * Data access interface for loading workout history.
 */
public interface WorkoutHistoryDataAccessInterface {
    /**
     * Retrieves all logged workouts from storage.
     *
     * @return the list of all logged workouts
     */
    List<Workout> getAllWorkouts();

    // Added saveWorkout method for submit_workout use case in log_workout
    void saveWorkout(Workout workout);
}
