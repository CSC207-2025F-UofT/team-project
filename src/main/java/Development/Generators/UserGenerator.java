package Development.Generators;

import Entities.User;
import Entities.UserProfile;

public class UserGenerator {
    public static User generate(UserProfile overrideProfile) {
        String username = GeneratorManager.getInstance().generateRandomNoun(2);
        String password = GeneratorManager.getInstance().generateRandomNoun(3);
        if (overrideProfile == null) {
            overrideProfile = UserProfileGenerator.generate(username);
        }
        return User.UserFactory(username, password, overrideProfile);
    }

    public static User generate() {
        return generate(null);
    }
}
