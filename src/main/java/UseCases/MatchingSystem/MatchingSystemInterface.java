package UseCases.MatchingSystem;

import UseCases.Core.UserContainer;

import java.util.HashSet;

public interface MatchingSystemInterface {
    public UserContainer[] suggest(UserContainer source, HashSet<String> seen, MatchingSystemConfig config);
    default public UserContainer[] suggest(UserContainer source, HashSet<String> seen) {
        return suggest(source, seen, new MatchingSystemConfig());
    }
}
