package use_case.log_workout.use_routine;

/**
 * Holds the input data required to create a workout from a routine.
 */
public class UseRoutineInputData {

    private final String routineId;

    public UseRoutineInputData(String routineId) {
        this.routineId = routineId;
    }

    public String getRoutineId() {
        return routineId;
    }
}
