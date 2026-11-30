package UseCases.MatchingSystem;

import UseCases.Core.UserContainer;

public interface MatchingSystemInterface {
    public UserContainer[] suggest(UserContainer source, MatchingSystemConfig config);
    default public UserContainer[] suggest(UserContainer source) {
        return suggest(source, new MatchingSystemConfig());
    }
}
