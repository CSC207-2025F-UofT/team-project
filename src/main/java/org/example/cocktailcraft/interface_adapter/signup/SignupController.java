package org.example.cocktailcraft.interface_adapter.signup;

import org.example.cocktailcraft.use_case.signup.SignupInputBoundary;
import org.example.cocktailcraft.use_case.signup.SignupInputData;

public class SignupController {

    private final SignupInputBoundary signupInteractor;

    public SignupController(SignupInputBoundary signupInteractor) {
        this.signupInteractor = signupInteractor;
    }

    public void execute(String username, String password,
                        String confirmation) {
        final SignupInputData inputData =
                new SignupInputData(username, password, confirmation);

        signupInteractor.execute(inputData);
    }
}
