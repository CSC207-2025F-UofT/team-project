package workout.use_cases.create_workout_draft;

/**
 * Input Boundary for the Create Workout Use Case.
 */
public interface CreateWorkoutInputBoundary {

    /**
     * Executes the Create Workout Use Case.
     *
     * @param inputData the input data
     */
    void execute(CreateWorkoutInputData inputData);
}