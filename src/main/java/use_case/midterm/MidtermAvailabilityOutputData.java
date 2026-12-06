package use_case.midterm;

/**
 * Whether the player can sit a midterm right now.
 */
public class MidtermAvailabilityOutputData {

    private final boolean atExamCentre;
    private final boolean alreadySat;

    /**
     * @param atExamCentre true if the player is at the Exam Centre in a game that is still going
     * @param alreadySat   true if they have already sat today's midterm
     */
    public MidtermAvailabilityOutputData(boolean atExamCentre, boolean alreadySat) {
        this.atExamCentre = atExamCentre;
        this.alreadySat = alreadySat;
    }

    public boolean isAtExamCentre() {
        return atExamCentre;
    }

    public boolean isAlreadySat() {
        return alreadySat;
    }
}
