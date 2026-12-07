package interface_adapter.intro;

import use_case.view_intro.ViewIntroInputBoundary;
import use_case.view_intro.ViewIntroInputData;

/**
 * Turns button presses on the main menu and the intro screen into calls
 * on the intro use case.
 */
public class ViewIntroController {

    private final ViewIntroInputBoundary viewIntroInteractor;

    public ViewIntroController(ViewIntroInputBoundary viewIntroInteractor) {
        this.viewIntroInteractor = viewIntroInteractor;
    }

    /** The player pressed New Game: read the intro, then start the week. */
    public void showBeforeNewGame() {
        viewIntroInteractor.execute(new ViewIntroInputData(true));
    }

    /** The player pressed How to play: read the intro, then come back. */
    public void showHowToPlay() {
        viewIntroInteractor.execute(new ViewIntroInputData(false));
    }

    /** The player pressed the button that goes back to the main menu. */
    public void leave() {
        viewIntroInteractor.leave();
    }
}
