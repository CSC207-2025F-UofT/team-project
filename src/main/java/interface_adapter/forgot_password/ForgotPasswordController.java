package interface_adapter.forgot_password;

import use_case.forgot_password.ForgotPasswordInputBoundary;
import use_case.forgot_password.ForgotPasswordInputData;

public class ForgotPasswordController {
    private final ForgotPasswordInputBoundary forgotPasswordInteractor;

    public ForgotPasswordController(ForgotPasswordInputBoundary forgotPasswordInteractor){
        this.forgotPasswordInteractor = forgotPasswordInteractor;
    }

    public void execute(String usernameOrEmail)
    {
        ForgotPasswordInputData forgotPasswordInputData = new ForgotPasswordInputData(usernameOrEmail);
        forgotPasswordInteractor.execute(forgotPasswordInputData);
    }

    public void switchToLoginView(){
        forgotPasswordInteractor.switchToLoginView();
    }
}
