package use_case.login;

import entity.User;
import home.socket.Client;
import use_case.data_access.UserDataAccessInterface;
import use_case.password_hasher.PasswordHasher;

import java.io.IOException;
import java.net.Socket;

public class LoginInteractor implements LoginInputBoundary{
    private final LoginOutputBoundary loginPresenter;
    private final UserDataAccessInterface userDataAccessObject;
    private final PasswordHasher passwordHasher;

    public LoginInteractor(LoginOutputBoundary loginPresenter,  UserDataAccessInterface userDataAccessObject,
                           PasswordHasher passwordHasher) {
        this.loginPresenter = loginPresenter;
        this.userDataAccessObject = userDataAccessObject;
        this.passwordHasher = passwordHasher;
    }

    public void execute(LoginInputData loginInputData){
        if(!userDataAccessObject.checkUsernameExist(loginInputData.getUsernameOrEmail()) &&
        !userDataAccessObject.checkEmailExist(loginInputData.getUsernameOrEmail())){
            loginPresenter.prepareFailView(new LoginOutputData("Invalid username/email or password"));
            return;
        }
        User user = userDataAccessObject.retrieveUserByUsernameOrEmail(loginInputData.getUsernameOrEmail());
        if(passwordHasher.verify(loginInputData.getPassword(), user.getSalt(), user.getPasswordHash())){
            loginPresenter.prepareSuccessView();
            return;
        }

        loginPresenter.prepareFailView(new LoginOutputData("Invalid username/email or password"));
    }

    public void switchToRegisterView(){
        loginPresenter.switchToRegisterView();
    }

    public void switchToForgotPasswordView(){
        loginPresenter.switchToForgotPasswordView();
    }
}
