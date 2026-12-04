package workout.use_cases.add_exercise;

/**
 * Defines the input boundary for adding a set to a workout exercise.
 */
public interface AddSetInputBoundary {

    /**
     * Adds a set to a workout exercise in the active workout draft.
     *
     * @param inputData the input data required to add the set
     */
    void execute(AddSetInputData inputData);
}