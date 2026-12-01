package interface_adapter.sign_up;

import use_case.sign_up.SignUpOutputBoundary;
import use_case.sign_up.SignUpOutputData;

/** Converts registration results into state that SignUpView can display. */
public class SignUpPresenter implements SignUpOutputBoundary {
    private final SignUpViewModel viewModel;

    public SignUpPresenter(SignUpViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(SignUpOutputData outputData) {
        viewModel.publish(outputData, "Account created successfully.");
    }

    @Override
    public void prepareFailView(String message) {
        viewModel.publish(null, message);
    }
}
