package interface_adapter.confirm_email;

import use_case.confirm_email.ConfirmEmailInputBoundary;
import use_case.confirm_email.ConfirmEmailInputData;

public class ConfirmEmailController{

    private final ConfirmEmailInputBoundary confirmEmailInteractor;

    public ConfirmEmailController(ConfirmEmailInputBoundary confirmEmailInteractor) {
        this.confirmEmailInteractor = confirmEmailInteractor;
    }

    public void execute(String code){
        final ConfirmEmailInputData confirmEmailInputData = new ConfirmEmailInputData(code);
        confirmEmailInteractor.execute(confirmEmailInputData);
    }

    public void resendCode(){
        confirmEmailInteractor.resendCode();
    }

    public void cancel(){
        confirmEmailInteractor.cancel();
    }
}
