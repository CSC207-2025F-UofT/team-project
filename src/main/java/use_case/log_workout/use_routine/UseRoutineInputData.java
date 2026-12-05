package use_case.log_workout.use_routine;

/**
 * Holds the input data required to create a workout from a routine.
 */
public class UseRoutineInputData {

    private final String routineId;
    private final boolean changeWorkoutName;

    public UseRoutineInputData(String routineId, boolean changeWorkoutName) {
        this.routineId = routineId;
        this.changeWorkoutName = changeWorkoutName;
    }

    public String getRoutineId() {
        return routineId;
    }

    public boolean shouldChangeWorkoutName() {
        return changeWorkoutName;
    }
}
