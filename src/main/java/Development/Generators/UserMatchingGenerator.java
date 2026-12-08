package Development.Generators;

import UseCases.Core.UserMatchingData;

public class UserMatchingGenerator {
    public static UserMatchingData generate(String username) {
        return new UserMatchingData(username);
    }
}
