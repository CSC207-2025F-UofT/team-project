package org.example.cocktailcraft.interface_adapter.login;

import org.example.cocktailcraft.use_case.login.LoginInputBoundary;
import org.example.cocktailcraft.use_case.login.LoginInputData;

public class LoginController {

    private final LoginInputBoundary loginInteractor;

    public LoginController(LoginInputBoundary loginInteractor) {
        this.loginInteractor = loginInteractor;
    }

    public void execute(String username, String password) {
        final LoginInputData inputData =
                new LoginInputData(username, password);

        loginInteractor.execute(inputData);
    }
}
