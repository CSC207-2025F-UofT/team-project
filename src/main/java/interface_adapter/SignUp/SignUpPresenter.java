package interface_adapter.SignUp;

import use_case.sign_up.SignUpOutputBoundary;
import use_case.sign_up.SignUpOutputData;

public class SignUpPresenter implements SignUpOutputBoundary {
    private final SignUpViewModel signUpViewModel;

    public SignUpPresenter(SignUpViewModel signUpViewModel) {
        this.signUpViewModel = signUpViewModel;
    }

    @Override
    public void prepareSuccessView(SignUpOutputData outputData) {
        SignUpState state = signUpViewModel.getState();
        state.setSuccess(true);
        state.setErrorMessage("");

        signUpViewModel.setState(state);
        signUpViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String error){
        SignUpState state = signUpViewModel.getState();

        state.setSuccess(false);
        state.setErrorMessage(error);

        signUpViewModel.setState(state);
        signUpViewModel.firePropertyChanged();
    }
}
