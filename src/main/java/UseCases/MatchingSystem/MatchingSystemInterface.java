package UseCases.MatchingSystem;

import UseCases.Core.UserContainer;

import java.util.HashSet;

public interface MatchingSystemInterface {
    public UserContainer[] suggest(UserContainer source, MatchingSystemConfig config);
    default public UserContainer[] suggest(UserContainer source) {
        return suggest(source, new MatchingSystemConfig());
    }
}
