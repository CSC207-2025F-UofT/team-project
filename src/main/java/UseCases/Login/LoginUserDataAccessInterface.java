package UseCases.Login;

import DataAccess.UserDataAccessInterface;

public interface LoginUserDataAccessInterface extends UserDataAccessInterface{
    void setCurrentUsername(String name);
}
