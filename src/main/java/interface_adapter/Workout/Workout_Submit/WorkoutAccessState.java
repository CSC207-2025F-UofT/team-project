package interface_adapter.Workout.Workout_Submit;

import use_case.log_workout.WorkoutData;

public class WorkoutAccessState {

    private WorkoutData workoutData;

    public WorkoutData getWorkoutData() {
        return workoutData;
    }

    public void setWorkoutData(WorkoutData workoutData) {
        this.workoutData = workoutData;
    }
}
