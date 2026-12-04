package workout.use_cases.remove_exercise;

/**
 * Defines the input boundary for removing a set from a workout exercise.
 */
public interface RemoveSetInputBoundary {

    /**
     * Removes a set from a workout exercise in the active workout draft.
     *
     * @param inputData the input data required to remove the set
     */
    void execute(RemoveSetInputData inputData);
}

