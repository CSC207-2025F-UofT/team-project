package UseCases.Suggest;

import UseCases.Core.MatchedCandidate;
import UseCases.Core.MatchingManager;

public class SuggestInteractor implements SuggestInputBoundary {
    private final SuggestOutputBoundary presenter;

    public SuggestInteractor(SuggestOutputBoundary presenter) {
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        MatchedCandidate suggestion = MatchingManager.getInstance().pollCandidate();
        MatchingManager.getInstance().addSeen(suggestion);
        presenter.prepareSuggestion(new SuggestOutputData(suggestion));
    }
}
