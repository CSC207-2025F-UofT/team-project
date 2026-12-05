package use_case.workout_history;

import entity.Workout;

import java.util.List;

public interface WorkoutHistoryDataAccessInterface {
    List<Workout> getAllWorkouts();
}
