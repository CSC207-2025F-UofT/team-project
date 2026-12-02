package interface_adapter.SignUp;

import use_case.sign_up.SignUpOutputBoundary;
import use_case.sign_up.SignUpOutputData;

import interface_adapter.ViewManagerModel;
import interface_adapter.ViewNames;

public class SignUpPresenter implements SignUpOutputBoundary {
    private final SignUpViewModel signUpViewModel;
    private final ViewManagerModel viewManagerModel;

    public SignUpPresenter(SignUpViewModel signUpViewModel, ViewManagerModel viewManagerModel) {
        this.signUpViewModel = signUpViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(SignUpOutputData outputData) {
        SignUpState state = signUpViewModel.getState();
        state.setSuccess(true);
        state.setErrorMessage("");

        signUpViewModel.setState(state);
        signUpViewModel.firePropertyChanged();

        viewManagerModel.setState(ViewNames.WELCOME);
        viewManagerModel.firePropertyChanged();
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
