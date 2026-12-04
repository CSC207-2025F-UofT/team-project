package interface_adapter.result;

import entity.GameStatus;

/**
 * What the win or lose screen shows. Every presenter that can end the game
 * builds its state with {@link #forFinishedGame}, so the wording is the same
 * whichever action ended the game.
 */
public class ResultState {

    public static final String WON_TEXT = "You survived the week at UofT!";
    public static final String STAT_ZERO_TEXT =
            "That was the last straw. One of your stats has hit 0, and your semester is over.";
    public static final String LOW_ACADEMIC_TEXT = "Your Academic Survival is below 60.";

    private boolean won;
    private String message = "";
    private String lastEvent = "";

    /**
     * Builds the result for a game that has just been won or lost.
     * A loss with any of the three main stats at 0 is a stat loss;
     * any other loss is the end-of-week Academic Survival check.
     */
    public static ResultState forFinishedGame(GameStatus status, int energy, int sanity,
                                              int academicSurvival) {
        ResultState state = new ResultState();
        state.setWon(status == GameStatus.WON);
        if (state.isWon()) {
            state.setMessage(WON_TEXT);
        } else if (energy == 0 || sanity == 0 || academicSurvival == 0) {
            state.setMessage(STAT_ZERO_TEXT);
        } else {
            state.setMessage(LOW_ACADEMIC_TEXT);
        }
        return state;
    }

    public boolean isWon() {
        return won;
    }

    public void setWon(boolean won) {
        this.won = won;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    /** What happened just before the game ended, e.g. the NPC's last reply. Empty if nothing. */
    public String getLastEvent() {
        return lastEvent;
    }

    public void setLastEvent(String lastEvent) {
        this.lastEvent = lastEvent == null ? "" : lastEvent;
    }
}
