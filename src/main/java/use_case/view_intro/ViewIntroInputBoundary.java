package use_case.view_intro;

/** What the intro use case can be asked to do. */
public interface ViewIntroInputBoundary {

    /** Opens the intro at its first page. */
    void execute(ViewIntroInputData inputData);

    /** The player has read enough and goes back to the main menu. */
    void leave();
}
