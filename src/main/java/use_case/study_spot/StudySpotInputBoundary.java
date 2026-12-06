package use_case.study_spot;

/** What the Race for a Robarts Seat use case can be asked to do. */
public interface StudySpotInputBoundary {

    /** Works out whether there is a race to play where the player is standing. */
    void lookAround();

    /** The player walks in to look for a seat: opens the race screen. */
    void start();

    /** The player clicked (or ran out of time). This is the part that changes the game. */
    void execute(StudySpotInputData inputData);

    /** The player has seen how the race went and leaves. */
    void leave();
}
