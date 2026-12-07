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

    /**
     * Saves the given workout to persistent storage.
     *
     * @param workout the workout to save
     */
    void saveWorkout(Workout workout);
}
