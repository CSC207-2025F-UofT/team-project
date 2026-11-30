package UseCases.MatchingSystem;

import UseCases.Core.UserContainer;

public class BasicMatching implements MatchingSystemInterface {
    @Override
    public UserContainer[] suggest(UserContainer source, MatchingSystemConfig config) {
        return new UserContainer[0];
    }
}
