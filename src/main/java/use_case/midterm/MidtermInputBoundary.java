package use_case.midterm;

/**
 * What the Midterm from Hell use case can be asked to do.
 */
public interface MidtermInputBoundary {

    /** Works out whether there is a midterm to sit where the player is standing. */
    void lookAround();

    /** The player sits down: picks the words and how long they stay on screen. */
    void start();

    /** The player hands in what they remember. This is the part that changes the game. */
    void submit(SubmitMidtermInputData inputData);

    /** The player has read their result and leaves the exam. */
    void leave();
}
