package interface_adapter.study_spot;

import use_case.study_spot.StudySpotInputBoundary;
import use_case.study_spot.StudySpotInputData;

public class StudySpotController {

    private final StudySpotInputBoundary interactor;

    public StudySpotController(StudySpotInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(long reactionTime, boolean earlyClick) {
        StudySpotInputData inputData = new StudySpotInputData(reactionTime, earlyClick);

        interactor.execute(inputData);
    }
}