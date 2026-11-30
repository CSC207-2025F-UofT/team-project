package org.example.cocktailcraft.interface_adapter.signup;

import org.example.cocktailcraft.use_case.signup.SignupOutputBoundary;
import org.example.cocktailcraft.use_case.signup.SignupOutputData;

public class SignupPresenter implements SignupOutputBoundary {

    private final SignupViewModel signupViewModel;

    public SignupPresenter(SignupViewModel signupViewModel) {
        this.signupViewModel = signupViewModel;
    }

    @Override
    public void prepareSuccessView(SignupOutputData outputData) {
        final SignupState state = new SignupState();

        state.setUsername(outputData.getUsername());
        state.setSignupSuccessful(true);

        signupViewModel.setState(state);
        signupViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final SignupState state = new SignupState();

        state.setErrorMessage(errorMessage);
        state.setSignupSuccessful(false);

        signupViewModel.setState(state);
        signupViewModel.notifyStateChanged();
    }
}
