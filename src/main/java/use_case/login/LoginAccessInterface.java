package use_case.login;

import entity.user.User;

public interface LoginAccessInterface {
    User getUser(String username);

}
