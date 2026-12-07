package use_case.midterm;

/**
 * What the Midterm from Hell use case can ask the presenter to show.
 */
public interface MidtermOutputBoundary {

    /** Whether there is a midterm to sit here, for the "Sit the midterm" button. */
    void prepareAvailabilityView(MidtermAvailabilityOutputData outputData);

    /** The paper has been handed out: show the words and start the clock. */
    void prepareMemorizeView(StartMidtermOutputData outputData);

    /** The paper has been marked: show the score and the new stats. */
    void prepareResultView(MidtermResultOutputData outputData);

    /** Something stopped the midterm; nothing in the game changed. */
    void prepareFailView(String errorMessage);

    /** Go back to the game screen. */
    void prepareGameView();
}
