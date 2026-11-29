package use_case.set_profile_picture;

import entity.User;

public interface SetProfilePictureUserDataAccessInterface {
    String getCurrentUsername();
    User get(String username);
    void save(User user);
}
