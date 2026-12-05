package adapters.login;

import uses.login.LoginInputBoundary;
import uses.login.LoginInputData;

public class LoginController {
    final LoginInputBoundary interactor;

    public LoginController(LoginInputBoundary boundary) {
        interactor = boundary;
    }

    public void execute(String name, String Pass) {
        LoginInputData data = new LoginInputData(name, Pass);
        interactor.execute(data);
    }
}
