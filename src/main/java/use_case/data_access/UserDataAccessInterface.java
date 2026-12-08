package use_case.data_access;

import entity.User;

public interface UserDataAccessInterface {
    void saveUser(User user);
    boolean checkUsernameExist(String username);
    boolean checkEmailExist(String email);
    void changePassword(User user, String passwordHash, String salt);
    User retrieveUserByUsernameOrEmail(String usernameOrEmail);
}
