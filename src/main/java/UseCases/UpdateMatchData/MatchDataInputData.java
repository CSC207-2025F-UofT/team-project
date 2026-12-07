package UseCases.UpdateMatchData;

import Entities.User;
import BoundaryData.InputData;

public class MatchDataInputData extends InputData{
    private final User matchCandidateUser;
    private final boolean swipe;

    public MatchDataInputData(User matchCandidateUser, boolean swipe) {
        this.matchCandidateUser = matchCandidateUser;
        this.swipe = swipe;
    }

    User getMatchCandidate() {
        return this.matchCandidateUser;
    }

    boolean getSwipe() {
        return this.swipe;
    }
}
