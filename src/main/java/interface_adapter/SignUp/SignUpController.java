package interface_adapter.SignUp;

import use_case.sign_up.SignUpInputBoundary;
import use_case.sign_up.SignUpInputData;

public class SignUpController {

    private final SignUpInputBoundary signUpInteractor;

    public SignUpController(SignUpInputBoundary signUpInteractor) {
        this.signUpInteractor = signUpInteractor;
    }

    public void execute(String username, String password, String name, String zipCode, String countryCode,
                        String confirmPassword) {
        SignUpInputData inputData = new SignUpInputData(
                username, password, confirmPassword, name, zipCode,countryCode
        );
        signUpInteractor.execute(inputData);
    }

    
}
