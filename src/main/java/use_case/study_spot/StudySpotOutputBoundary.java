package use_case.study_spot;

/** What the Race for a Robarts Seat use case can ask the presenter to show. */
public interface StudySpotOutputBoundary {

    /** Whether there is a race to play here, for the "Race for a seat" button. */
    void prepareAvailabilityView(boolean atRobarts);

    /** Open the race screen, ready for a new race. */
    void prepareRaceView();

    /** The race has been judged: show the result and the new stats. */
    void prepareSuccessView(StudySpotOutputData outputData);

    /** Something stopped the race; nothing in the game changed. */
    void prepareFailView(String error);

    /** Go back to the game screen. */
    void prepareGameView();
}
