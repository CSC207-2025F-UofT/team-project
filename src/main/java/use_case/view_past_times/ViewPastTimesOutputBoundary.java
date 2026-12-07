package use_case.view_past_times;

public interface ViewPastTimesOutputBoundary {

    /** Show the past times matching the filters (possibly none). */
    void prepareSuccessView(ViewPastTimesOutputData outputData);

    void prepareFailView(String errorMessage);
}
