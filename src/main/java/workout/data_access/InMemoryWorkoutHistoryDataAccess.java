package workout.data_access;

import workout.entities.Workout;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides an in-memory implementation of workout history data access.
 */
public class InMemoryWorkoutHistoryDataAccess implements WorkoutHistoryDataAccessInterface {

    private final List<Workout> workouts = new ArrayList<>();

    /**
     * Saves a completed workout to the in-memory workout history.
     *
     * @param workout the completed workout to save
     */
    @Override
    public void saveWorkout(Workout workout) {
        workouts.add(workout);
    }

    /**
     * Returns all workouts currently stored in memory.
     *
     * @return a copy of the stored workouts
     */
    public List<Workout> getWorkouts() {
        return new ArrayList<>(workouts);
    }
}
