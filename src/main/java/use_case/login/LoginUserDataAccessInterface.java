package use_case.login;

import entity.Cuber;

public interface LoginUserDataAccessInterface {
    boolean existsByName(String username);
    Cuber get(String username);
    void setCurrentUsername(String username);
}
