package use_case.study_spot;

public interface StudySpotOutputBoundary {

    void prepareSuccessView(StudySpotOutputData outputData);

    void prepareFailView(String error);
}
