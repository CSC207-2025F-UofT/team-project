package use_case.view_profile;

import entity.User;

public interface ViewProfileUserDataAccessInterface {
    String getCurrentUsername();
    User get(String username);
}