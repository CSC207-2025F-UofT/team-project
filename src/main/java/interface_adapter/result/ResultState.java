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

    /** What the don says to the player at the end, for each way a game can finish (Story 16). */
    public static final String WON_DON_LINE = "You made it. I knew you would. Mostly.";
    public static final String STAT_ZERO_DON_LINE =
            "That was a rough one. Sleep, eat something, then come and find me. We go again.";
    public static final String LOW_ACADEMIC_DON_LINE = "So close. Next week we start at Robarts, deal?";

    private boolean won;
    private String message = "";
    private String lastEvent = "";
    private String donLine = "";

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
            state.setDonLine(WON_DON_LINE);
        } else if (energy == 0 || sanity == 0 || academicSurvival == 0) {
            state.setMessage(STAT_ZERO_TEXT);
            state.setDonLine(STAT_ZERO_DON_LINE);
        } else {
            state.setMessage(LOW_ACADEMIC_TEXT);
            state.setDonLine(LOW_ACADEMIC_DON_LINE);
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

    /** The don's last word on how the week went. Empty until a game has finished. */
    public String getDonLine() {
        return donLine;
    }

    public void setDonLine(String donLine) {
        this.donLine = donLine;
    }

    /** What happened just before the game ended, e.g. the NPC's last reply. Empty if nothing. */
    public String getLastEvent() {
        return lastEvent;
    }

    public void setLastEvent(String lastEvent) {
        this.lastEvent = lastEvent == null ? "" : lastEvent;
    }
}
