package UseCases.MatchingSystem;

import UseCases.Core.UserContainer;

public interface MatchingSystemInterface {
    public UserContainer[] suggest(UserContainer source, MatchingSystemConfig config);
    public UserContainer[] suggest(UserContainer source);
}
