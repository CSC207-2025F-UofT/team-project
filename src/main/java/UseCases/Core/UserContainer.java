package UseCases.Core;

import Entities.User;

/**
 * Container data structure storing a User and its UserQuestionnaireData
 */
public class UserContainer {
    private final User user;
    private final UserQuestionnaireData userQuestionnaireData;
    private final UserMatchingData userMatchingData;
    private final MusicProfile musicProfile;

    public UserContainer(User user, UserQuestionnaireData userQuestionnaireData, UserMatchingData userMatchingData,
                         MusicProfile musicProfile) {
        this.user = user;
        this.userQuestionnaireData = userQuestionnaireData;
        this.userMatchingData = userMatchingData;
        this.musicProfile = musicProfile;
    }

    /**
     * @return the User entity instance
     */
    public User getUser() {
        return user;
    }

    /**
     * @return the user's UserQuestionnaireData instance
     */
    public UserQuestionnaireData getUserQuestionnaireData() {
        return userQuestionnaireData;
    }

    /**
     * @return the username of this user
     */
    public String getUsername() {
        return user.getUsername();
    }

    public UserMatchingData getUserMatchingData() {
        return userMatchingData;
    }

    public MusicProfile getMusicProfile() {return musicProfile;}

}

