package interface_adapter.confirm_email;

import use_case.confirm_email.ConfirmEmailInputBoundary;

public class ConfirmEmailController{

    private final ConfirmEmailInputBoundary confirmEmailInteractor;

    public ConfirmEmailController(ConfirmEmailInputBoundary confirmEmailInteractor) {
        this.confirmEmailInteractor = confirmEmailInteractor;
    }

    public void execute(String code){
        confirmEmailInteractor.execute(code);
    }
}
