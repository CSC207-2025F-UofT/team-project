package use_case.confirm_email;

import use_case.register.PendingRegistration;
import use_case.verification.VerificationService;

public class ConfirmEmailInteractor implements ConfirmEmailInputBoundary{

    private final ConfirmEmailOutputBoundary confirmEmailPresenter;
    private final VerificationService verificationService;
    private final PendingRegistration pendingRegistration;

    public ConfirmEmailInteractor(ConfirmEmailOutputBoundary confirmEmailPresenter, VerificationService verificationService,
                                  PendingRegistration pendingRegistration) {
        this.confirmEmailPresenter = confirmEmailPresenter;
        this.verificationService = verificationService;
        this.pendingRegistration = pendingRegistration;
    }
    public void execute(ConfirmEmailInputData confirmEmailInputData){
        if(verificationService.verifyCode(confirmEmailInputData.getCode())) {
            confirmEmailPresenter.prepareSuccessView();
            return;
        }
        confirmEmailPresenter.prepareFailView(new ConfirmEmailOutputData("Incorrect Code. Please try again."));
    }

    public void resendCode(){
        try {
            verificationService.sendCode(pendingRegistration.getEmail());
        }
        catch (IllegalStateException e){
            confirmEmailPresenter.prepareFailView(new ConfirmEmailOutputData("An unexpected error occurred. Please try again."));
            return;
        }
        confirmEmailPresenter.prepareSuccessMessage(new ConfirmEmailOutputData("Email has been resent"));
    }

    public void cancel(){
        pendingRegistration.clear();
        verificationService.resetCode();
        confirmEmailPresenter.switchToRegisterView();
    }
    public void switchToMainView(){
        //need to implement
    }
}
