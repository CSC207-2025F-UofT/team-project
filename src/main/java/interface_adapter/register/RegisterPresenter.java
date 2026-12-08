package interface_adapter.register;

import interface_adapter.ViewManagerModel;
import interface_adapter.confirm_email.ConfirmEmailViewModel;
import interface_adapter.login.LoginViewModel;
import use_case.register.RegisterOutputBoundary;
import use_case.register.RegisterOutputData;

public class RegisterPresenter implements RegisterOutputBoundary {

    private final RegisterViewModel registerViewModel;
    private final ViewManagerModel viewManagerModel;

    public RegisterPresenter(RegisterViewModel registerViewModel, ViewManagerModel viewManagerModel) {
        this.registerViewModel = registerViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    public void prepareFailView(RegisterOutputData registerOutputData) {
        RegisterState registerState = registerViewModel.getState();
        registerState.setErrorMessage(registerOutputData.getError());
        registerState.setAction(RegisterState.RegisterViewActions.MESSAGE);
        registerViewModel.notifyStateChanged();
    }

    public void prepareSuccessView() {
        viewManagerModel.setState(ConfirmEmailViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        viewManagerModel.setState("home");
        viewManagerModel.notifyViewChanged();
    }

    public void switchToLoginView(){
        RegisterState registerState = registerViewModel.getState();
        registerState.setAction(RegisterState.RegisterViewActions.CLEAR_FIELDS);
        registerViewModel.notifyStateChanged();

        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}
