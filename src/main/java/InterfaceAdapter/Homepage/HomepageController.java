package InterfaceAdapter.Homepage;

import UseCases.UpdateMatchData.MatchDataInputBoundary;
import UseCases.UpdateMatchData.MatchDataInputData;
import UseCases.ViewHomepage.ViewHomepageInputBoundary;

public class HomepageController {
    private final ViewHomepageInputBoundary viewHomepageInteractor;
    private final MatchDataInputBoundary matchDataInteractor;

    public HomepageController(
            ViewHomepageInputBoundary viewHomepageInteractor,
            MatchDataInputBoundary matchDataInteractor) {
        this.viewHomepageInteractor = viewHomepageInteractor;
        this.matchDataInteractor = matchDataInteractor;
    }

    public void execute() {
        viewHomepageInteractor.execute();
    }

    public void yes(String matchCandidateUsername) {
        updateMatchData(matchCandidateUsername, true);
    }

    public void no(String matchCandidateUsername) {
        updateMatchData(matchCandidateUsername, false);
    }

    private void updateMatchData(String matchCandidateUsername, boolean swipe) {
        matchDataInteractor.execute(new MatchDataInputData(matchCandidateUsername, swipe));
    }
}
