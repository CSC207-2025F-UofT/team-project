package interface_adapter.midterm;

/**
 * Whether the "Sit the midterm" button should be on screen.
 */
public class MidtermEntryState {

    private boolean atExamCentre = false;
    private boolean alreadySat = false;

    /** True while the player is at the Exam Centre in a game that is still going. */
    public boolean isAtExamCentre() {
        return atExamCentre;
    }

    public void setAtExamCentre(boolean atExamCentre) {
        this.atExamCentre = atExamCentre;
    }

    /** True if today's midterm has been sat, so there is nothing left to do here. */
    public boolean isAlreadySat() {
        return alreadySat;
    }

    public void setAlreadySat(boolean alreadySat) {
        this.alreadySat = alreadySat;
    }
}
