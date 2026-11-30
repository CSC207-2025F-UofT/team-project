package use_case.delete_task;

/** Receives the result of a Delete Task request. */
public interface DeleteTaskOutputBoundary {

    void prepareSuccessView(DeleteTaskOutputData outputData);

    void prepareFailView(String message);
}
