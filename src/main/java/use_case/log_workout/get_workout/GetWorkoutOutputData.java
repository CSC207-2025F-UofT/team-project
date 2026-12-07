package use_case.log_workout.get_workout;

import use_case.log_workout.WorkoutDraftData;

import java.util.List;

public class GetWorkoutOutputData {

    private final WorkoutDraftData workoutDraftData;

    public GetWorkoutOutputData(WorkoutDraftData workoutDraftData) {
        this.workoutDraftData = workoutDraftData;
    }

    public WorkoutDraftData getWorkoutDraftData() {
        return workoutDraftData;
    }

}
