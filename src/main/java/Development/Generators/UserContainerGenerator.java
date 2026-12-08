package Development.Generators;

import Entities.User;
import UseCases.Core.MusicProfile;
import UseCases.Core.UserContainer;
import UseCases.Core.UserMatchingData;
import UseCases.Core.UserQuestionnaireData;

public class UserContainerGenerator {
    public static UserContainer generate() {
        User user = UserGenerator.generate();
        UserQuestionnaireData userQuestionnaireData = UserQuestionnaireGenerator.generate(user.getUsername());
        UserMatchingData userMatchingData = UserMatchingGenerator.generate(user.getUsername());
        MusicProfile musicProfile = MusicProfileGenerator.generate(user.getUserProfile().getSpotifyUserId());
        return new UserContainer(user, userQuestionnaireData, userMatchingData, musicProfile);
    }
}
