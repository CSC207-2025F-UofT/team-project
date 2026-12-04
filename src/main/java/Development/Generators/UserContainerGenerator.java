package Development.Generators;

import Entities.User;
import Entities.UserProfile;
import UseCases.Core.UserContainer;
import UseCases.Core.UserMatchingData;
import UseCases.Core.UserQuestionnaireData;

public class UserContainerGenerator {
    public static UserContainer generate() {
        User user = UserGenerator.generate();
        UserQuestionnaireData userQuestionnaireData = UserQuestionnaireGenerator.generate(user.getUsername());
        UserMatchingData userMatchingData = UserMatchingGenerator.generate(user.getUsername());
        return new UserContainer(user, userQuestionnaireData, userMatchingData);
    }
}
