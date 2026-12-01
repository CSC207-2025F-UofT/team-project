package interface_adapter.sign_up;

import use_case.sign_up.SignUpInputBoundary;
import use_case.sign_up.SignUpInputData;
import entity.Country;

public class SignUpController {

    private final SignUpInputBoundary signUpInteractor;

    public SignUpController(SignUpInputBoundary signUpInteractor) {
        this.signUpInteractor = signUpInteractor;
    }

    public void signUp(String username, String password, Country countryCode) {
        SignUpInputData inputData =
                new SignUpInputData(username, password, countryCode);

        signUpInteractor.execute(inputData);
    }
}