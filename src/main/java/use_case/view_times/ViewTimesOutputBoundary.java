package use_case.view_times;


public interface ViewTimesOutputBoundary {

    void prepareSuccessView(ViewTimesOutputData viewTimesOutputData);

    void prepareFailView(String ErrorMessage);

}
