package use_case.confirm_email;

import use_case.verification.VerificationService;

public class ConfirmEmailInteractor implements ConfirmEmailInputBoundary{

    private final ConfirmEmailOutputBoundary confirmEmailPresenter;
    private final VerificationService verificationService;

    ConfirmEmailInteractor(ConfirmEmailOutputBoundary confirmEmailPresenter, VerificationService verificationService){
        this.confirmEmailPresenter = confirmEmailPresenter;
        this.verificationService = verificationService;
    }
    public void execute(String code){
    }
}
