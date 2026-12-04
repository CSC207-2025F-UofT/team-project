package interface_adapter.signup;

import use_case.signup.SignUpOutputBoundary;
import use_case.signup.SignUpOutputData;

public class SignUpPresenter implements SignUpOutputBoundary {
    private final SignUpViewModel viewModel;

    public SignUpPresenter(SignUpViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(SignUpOutputData data) {
        // Pass success information to ViewModel
        viewModel.setResult(true, "Registration successful, "
                        + data.getUserName() + "!");
    }

    @Override
    // Pass failure information to ViewModel
    public void prepareFailureView(String error) {
        viewModel.setResult(false, error);
    }
}
