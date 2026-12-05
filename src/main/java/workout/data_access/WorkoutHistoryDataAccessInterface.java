package workout.data_access;

import workout.entities.Workout;

/**
 * Provides access to stored workout history.
 */
public interface WorkoutHistoryDataAccessInterface {

    /**
     * Saves a completed workout to workout history.
     *
     * @param workout the completed workout to save
     */
    void saveWorkout(Workout workout);
}
