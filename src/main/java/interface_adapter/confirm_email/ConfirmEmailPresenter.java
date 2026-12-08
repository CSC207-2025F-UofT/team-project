package interface_adapter.confirm_email;

import interface_adapter.ViewManagerModel;
import interface_adapter.forgot_password.ForgotPasswordViewModel;
import interface_adapter.register.RegisterState;
import interface_adapter.register.RegisterViewModel;
import interface_adapter.reset_password.ResetPasswordViewModel;
import use_case.confirm_email.ConfirmEmailOutputBoundary;
import use_case.confirm_email.ConfirmEmailOutputData;

public class ConfirmEmailPresenter implements ConfirmEmailOutputBoundary {

    private final ConfirmEmailViewModel confirmEmailViewModel;
    private final ViewManagerModel viewManagerModel;
    private final RegisterViewModel registerViewModel;
    private final ForgotPasswordViewModel forgotPasswordViewModel;

    public ConfirmEmailPresenter(ConfirmEmailViewModel confirmEmailViewModel, ViewManagerModel viewManagerModel,
                                 RegisterViewModel registerViewModel, ForgotPasswordViewModel forgotPasswordViewModel) {
        this.confirmEmailViewModel = confirmEmailViewModel;
        this.viewManagerModel = viewManagerModel;
        this.registerViewModel = registerViewModel;
        this.forgotPasswordViewModel = forgotPasswordViewModel;
    }

    public void completeRegistration(){
        confirmEmailViewModel.setAction(ConfirmEmailViewModel.ConfirmEmailViewActions.CLEAR_FIELDS);
        confirmEmailViewModel.notifyStateChanged();

        RegisterState registerState = registerViewModel.getState();
        registerState.setAction(RegisterState.RegisterViewActions.CLEAR_FIELDS);
        registerViewModel.notifyStateChanged();

        viewManagerModel.setState("after confirmEmail");
        viewManagerModel.notifyViewChanged();
    }

    public void completeForgotPassword(){
        confirmEmailViewModel.setAction(ConfirmEmailViewModel.ConfirmEmailViewActions.CLEAR_FIELDS);
        confirmEmailViewModel.notifyStateChanged();

        forgotPasswordViewModel.setAction(ForgotPasswordViewModel.ForgotPasswordViewActions.CLEAR_FIELDS);
        forgotPasswordViewModel.notifyViewChanged();

        viewManagerModel.setState(ResetPasswordViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    public void switchToRegisterView(){
        confirmEmailViewModel.setAction(ConfirmEmailViewModel.ConfirmEmailViewActions.CLEAR_FIELDS);
        confirmEmailViewModel.notifyStateChanged();

        viewManagerModel.setState(RegisterViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    public void switchToForgotPasswordView(){
        confirmEmailViewModel.setAction(ConfirmEmailViewModel.ConfirmEmailViewActions.CLEAR_FIELDS);
        confirmEmailViewModel.notifyStateChanged();

        viewManagerModel.setState(ForgotPasswordViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    public void prepareMessage(ConfirmEmailOutputData confirmEmailOutputData){
        confirmEmailViewModel.setMessage(confirmEmailOutputData.getMessage());
        confirmEmailViewModel.setAction(ConfirmEmailViewModel.ConfirmEmailViewActions.MESSAGE);
        confirmEmailViewModel.notifyStateChanged();
    }
}
