package UseCases.Suggest;

import BoundaryData.OutputData;
import UseCases.Core.MatchedCandidate;

public class SuggestOutputData extends OutputData {
    private final MatchedCandidate suggestion;
    public SuggestOutputData(MatchedCandidate suggestion) {
        this.suggestion = suggestion;
    }

    public MatchedCandidate getSuggestion() {
        return suggestion;
    }
}
