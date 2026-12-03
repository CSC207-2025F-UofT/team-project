package UseCases.MatchingSystem;

import UseCases.Core.UserContainer;

//client id: b35d82ba6c844a83b07b3cb18628601e
//client secret: c522446f32a64152bc0a053a034a2e65

public class BasicMatching implements MatchingSystemInterface {
    @Override
    public UserContainer[] suggest(UserContainer source, MatchingSystemConfig config) {
        return new UserContainer[0];
    }

    @Override
    public UserContainer[] suggest(UserContainer source) {
        return suggest(source, new MatchingSystemConfig());
    }
}
