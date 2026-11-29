package use_case.use_case4_edit_events;

public interface EditEventsOutputBoundary {
    void prepareSuccessView(EditEventsOutputData output);

    void prepareFailView(String errorMessage);
}
