package Development.Generators;

import Entities.UserProfile;
import java.util.Random;

public class UserProfileGenerator {
    private static final String[] GENDERS = {"Male", "Female", "Non-Binary", "Other"};

    public static UserProfile generate(String username) {
        Random rand = new Random();
        String firstName = GeneratorManager.getInstance().generateRandomNoun();
        String lastName = GeneratorManager.getInstance().generateRandomNoun();
        int age = 18 + rand.nextInt(70);
        String gender = GENDERS[rand.nextInt(GENDERS.length)];
        String occupation = GeneratorManager.getInstance().generateRandomNoun(2);
        String biography = GeneratorManager.getInstance().generateRandomNoun(10, " ");
        return UserProfile.UserProfileFactory(username, firstName, lastName, age, gender,
                occupation, biography, "", "", "");
    }
}
