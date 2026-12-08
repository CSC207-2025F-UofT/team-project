package interface_adapter.forgot_password;

import frameworks_and_drivers.ViewManager;
import interface_adapter.ViewManagerModel;
import interface_adapter.confirm_email.ConfirmEmailViewModel;
import interface_adapter.login.LoginViewModel;
import use_case.forgot_password.ForgotPasswordOutputBoundary;
import use_case.forgot_password.ForgotPasswordOutputData;

public class ForgotPasswordPresenter implements ForgotPasswordOutputBoundary {

    private final ForgotPasswordViewModel forgotPasswordViewModel;
    private final ViewManagerModel viewManagerModel;

    public ForgotPasswordPresenter(ForgotPasswordViewModel forgotPasswordViewModel, ViewManagerModel viewManagerModel) {
        this.forgotPasswordViewModel = forgotPasswordViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void switchToLoginView() {
        forgotPasswordViewModel.setAction(ForgotPasswordViewModel.ForgotPasswordViewActions.CLEAR_FIELDS);
        forgotPasswordViewModel.notifyViewChanged();

        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareMessage(ForgotPasswordOutputData forgotPasswordOutputData){
        forgotPasswordViewModel.setErrorMessage(forgotPasswordOutputData.getMesssage());
        forgotPasswordViewModel.setAction(ForgotPasswordViewModel.ForgotPasswordViewActions.MESSAGE);
        forgotPasswordViewModel.notifyViewChanged();
    }

    @Override
    public void prepareSuccessView() {
        viewManagerModel.setState(ConfirmEmailViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}
