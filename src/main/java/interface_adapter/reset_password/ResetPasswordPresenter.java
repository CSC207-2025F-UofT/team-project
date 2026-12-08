package interface_adapter.reset_password;

import interface_adapter.ViewManagerModel;
import interface_adapter.forgot_password.ForgotPasswordViewModel;
import interface_adapter.login.LoginViewModel;
import use_case.reset_password.ResetPasswordOutputBoundary;
import use_case.reset_password.ResetPasswordOutputData;

public class ResetPasswordPresenter implements ResetPasswordOutputBoundary {

    private final ResetPasswordViewModel resetPasswordViewModel;
    private final ViewManagerModel viewManagerModel;
    private final ForgotPasswordViewModel forgotPasswordViewModel;


    public ResetPasswordPresenter(ResetPasswordViewModel resetPasswordViewModel, ViewManagerModel viewManagerModel,
                                  ForgotPasswordViewModel forgotPasswordViewModel) {
        this.resetPasswordViewModel = resetPasswordViewModel;
        this.viewManagerModel = viewManagerModel;
        this.forgotPasswordViewModel = forgotPasswordViewModel;
    }

    @Override
    public void prepareSuccessView(){
        resetPasswordViewModel.setAction(ResetPasswordViewModel.ResetPasswordViewActions.CLEAR_FIELDS);
        resetPasswordViewModel.notifyStateChanged();

        forgotPasswordViewModel.setAction(ForgotPasswordViewModel.ForgotPasswordViewActions.CLEAR_FIELDS);
        forgotPasswordViewModel.notifyViewChanged();

        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareMessage(ResetPasswordOutputData resetPasswordOutputData){
        resetPasswordViewModel.setMessage(resetPasswordOutputData.getMessage());
        resetPasswordViewModel.setAction(ResetPasswordViewModel.ResetPasswordViewActions.MESSAGE);
        resetPasswordViewModel.notifyStateChanged();
    }
}
