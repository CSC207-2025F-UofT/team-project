package adapters.signup;

import uses.signup.SignupOutputBoundary;

public class SignupPresenter implements SignupOutputBoundary {
    private final SignupViewModel viewModel;

    public SignupPresenter(SignupViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(SignupOutputData outputData) {
        viewModel.setSigningUp(false);
        viewModel.setSuccess(true);
        viewModel.setStatusMessage(outputData.getMessage());
        // In a real app, you might trigger a navigation event here
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setSigningUp(false);
        viewModel.setSuccess(false);
        viewModel.setStatusMessage(errorMessage);
    }
}