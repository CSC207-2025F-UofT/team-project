package use_case.view_intro;

/** What the intro use case can ask the presenter to show. */
public interface ViewIntroOutputBoundary {

    /** Show the intro, starting at its first page. */
    void prepareIntroView(ViewIntroOutputData outputData);

    /** Go back to the main menu. */
    void prepareMenuView();
}
