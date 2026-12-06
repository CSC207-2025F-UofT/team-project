package interface_adapter.study_spot;

import use_case.study_spot.StudySpotInputBoundary;
import use_case.study_spot.StudySpotInputData;

/**
 * Turns button presses on the game, location and race screens into
 * calls on the Robarts race use case.
 */
public class StudySpotController {

    private final StudySpotInputBoundary interactor;

    public StudySpotController(StudySpotInputBoundary interactor) {
        this.interactor = interactor;
    }

    /** The player may have moved, so check whether there is a race here. */
    public void lookAround() {
        interactor.lookAround();
    }

    /** The player pressed "Race for a seat". */
    public void start() {
        interactor.start();
    }

    /**
     * The race is over.
     *
     * @param reactionTime how long the click took, in milliseconds
     * @param earlyClick   true if the player clicked before a seat came up
     */
    public void execute(long reactionTime, boolean earlyClick) {
        interactor.execute(new StudySpotInputData(reactionTime, earlyClick));
    }

    /** The player pressed Back after the race. */
    public void leave() {
        interactor.leave();
    }
}
