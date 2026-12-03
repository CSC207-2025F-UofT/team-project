
package interface_adapter.register;

import use_case.register.RegisterOutputBoundary;
import use_case.register.RegisterOutputData;

public class RegisterPresenter implements RegisterOutputBoundary {

    private final RegisterViewModel registerViewModel;

    public RegisterPresenter(RegisterViewModel registerViewModel) {
        this.registerViewModel = registerViewModel;
    }

    @Override
    public void prepareSuccessView(RegisterOutputData outputData) {
        RegisterState state = new RegisterState();

        state.setUsername(outputData.getUsername());
        state.setRegistered(true);
        state.setErrorMessage("");

        registerViewModel.setState(state);
        registerViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        RegisterState state = new RegisterState();

        state.setRegistered(false);
        state.setErrorMessage(errorMessage);

        registerViewModel.setState(state);
        registerViewModel.firePropertyChanged();
    }
}
