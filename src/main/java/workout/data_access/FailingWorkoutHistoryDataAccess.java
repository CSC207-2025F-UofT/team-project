package workout.data_access;

import workout.entities.Workout;

/**
 * A workout history data-access implementation that simulates a saving failure.
 */
public class FailingWorkoutHistoryDataAccess implements WorkoutHistoryDataAccessInterface {

    /**
     * Simulates a failure when attempting to save a workout.
     *
     * @param workout the workout to save
     */
    @Override
    public void saveWorkout(Workout workout) {
        throw new RuntimeException("Simulated workout history saving failure.");
    }
}
