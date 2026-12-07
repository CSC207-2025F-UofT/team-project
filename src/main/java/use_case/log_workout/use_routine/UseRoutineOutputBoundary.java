package use_case.log_workout.use_routine;

/**
 * Output boundary for the use routine use case.
 */
public interface UseRoutineOutputBoundary {

    void prepareSuccessView(UseRoutineOutputData outputData);

    void prepareFailView(String errorMessage);
}
