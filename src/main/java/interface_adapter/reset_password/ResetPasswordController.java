package interface_adapter.reset_password;

import use_case.reset_password.ResetPasswordInputBoundary;
import use_case.reset_password.ResetPasswordInputData;

public class ResetPasswordController {
    private final ResetPasswordInputBoundary resetPasswordInteractor;

    public ResetPasswordController(ResetPasswordInputBoundary resetPasswordInteractor){
        this.resetPasswordInteractor = resetPasswordInteractor;
    }

    public void execute(String password, char[] confirmPassword){
        String confirmPasswordString = new String(confirmPassword);
        ResetPasswordInputData resetPasswordInputData = new ResetPasswordInputData(password, confirmPasswordString);
        resetPasswordInteractor.execute(resetPasswordInputData);
    }
}
