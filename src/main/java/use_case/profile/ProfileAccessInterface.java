package use_case.profile;

import entity.user.User;

public interface ProfileAccessInterface {

    User getUser(String username);
    void save(User user);
}
