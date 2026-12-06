package use_case.routine.delete;

public interface DeleteRoutineOutputBoundary {
    void prepareSuccessView(DeleteRoutineOutputData outputData);

    void prepareFailView(String errorMessage);
}
