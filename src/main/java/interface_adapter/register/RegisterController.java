
package interface_adapter.register;

import use_case.register.RegisterInputBoundary;
import use_case.register.RegisterInputData;

public class RegisterController {

    private final RegisterInputBoundary registerInteractor;

    public RegisterController(RegisterInputBoundary registerInteractor) {
        this.registerInteractor = registerInteractor;
    }

    public void execute(String username, String password,
                        String repeatPassword) {

        RegisterInputData inputData = new RegisterInputData(
                username, password, repeatPassword);

        registerInteractor.execute(inputData);
    }
}
