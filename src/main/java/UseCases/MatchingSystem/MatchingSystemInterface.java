package UseCases.MatchingSystem;

import UseCases.Core.MatchedCandidate;
import UseCases.Core.UserContainer;

public interface MatchingSystemInterface {
    public MatchedCandidate[] suggest(UserContainer source, MatchingSystemConfig config);
    default public MatchedCandidate[] suggest(UserContainer source) {
        return suggest(source, new MatchingSystemConfig());
    }
}
