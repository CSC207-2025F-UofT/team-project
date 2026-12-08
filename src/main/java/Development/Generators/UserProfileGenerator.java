package Development.Generators;

import Entities.UserProfile;
import java.util.Random;

public class UserProfileGenerator {
    private static final String[] GENDERS = {"Male", "Female", "Non-Binary", "Other"};
    private static final String[] CONTACT_BASE = {"https://www.instagram.com/", "https://www.facebook.com/",
            "https://linkedin.com/in/"};
    private static final String[] PFP_URL = {"a1.jpg", "a2.jpg", "a3.jpg", "a4.jpg", "a5.jpg"};

    public static UserProfile generate(String username) {
        Random rand = new Random();
        String firstName = GeneratorManager.getInstance().generateRandomNoun();
        String lastName = GeneratorManager.getInstance().generateRandomNoun();
        int age = 18 + rand.nextInt(70);
        String gender = GENDERS[rand.nextInt(GENDERS.length)];
        String occupation = GeneratorManager.getInstance().generateRandomNoun(2);
        String biography = GeneratorManager.getInstance().generateRandomNoun(10, " ");
        String contactUrl = CONTACT_BASE[rand.nextInt(CONTACT_BASE.length)] + firstName;
        String pfpUrl = PFP_URL[rand.nextInt(PFP_URL.length)];
        return UserProfile.UserProfileFactory(username, firstName, lastName, age, gender,
                occupation, biography, contactUrl, pfpUrl, MusicProfileGenerator.generateDemoSpotifyUserId());
    }
}
