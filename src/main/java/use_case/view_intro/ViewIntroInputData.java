package use_case.view_intro;

/**
 * Why the intro is being opened.
 */
public class ViewIntroInputData {

    private final boolean beforeNewGame;

    /**
     * @param beforeNewGame true if the player pressed New Game, so the
     *                      last page starts their week; false if they
     *                      pressed How to play and only want to read
     */
    public ViewIntroInputData(boolean beforeNewGame) {
        this.beforeNewGame = beforeNewGame;
    }

    public boolean isBeforeNewGame() {
        return beforeNewGame;
    }
}
