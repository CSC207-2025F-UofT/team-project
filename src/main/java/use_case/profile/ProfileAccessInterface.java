package use_case.profile;

import entity.user.User;

public class ProfileAccessInterface {

    User getUser(String username);
    void save(User user);
}
