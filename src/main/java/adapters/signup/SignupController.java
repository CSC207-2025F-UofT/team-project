package adapters.signup;

import uses.signup.SignupInputBoundary;
import uses.signup.SignupInputData;

public class SignupController {
    private final SignupInputBoundary inputBoundary;

    public SignupController(SignupInputBoundary inputBoundary) {
        this.inputBoundary = inputBoundary;
    }

    public void execute(String username, String password, String repeatPassword) {
        SignupInputData inputData = new SignupInputData(username, password, repeatPassword);
        inputBoundary.execute(inputData);
    }
}