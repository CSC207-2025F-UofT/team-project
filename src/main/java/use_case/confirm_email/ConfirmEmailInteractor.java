package use_case.confirm_email;

import entity.User;
import entity.UserFactory;
import interface_adapter.confirm_email.ConfirmEmailPresenter;
import use_case.UserSession;
import use_case.data_access.UserDataAccessInterface;
import use_case.register.PendingRegistration;
import use_case.verification.VerificationService;

public class ConfirmEmailInteractor implements ConfirmEmailInputBoundary{

    private final ConfirmEmailOutputBoundary confirmEmailPresenter;
    private final VerificationService verificationService;
    private final PendingRegistration pendingRegistration;
    private final UserDataAccessInterface userDataAccessObject;
    private final UserFactory userFactory;
    private final UserSession userSession;

    public ConfirmEmailInteractor(ConfirmEmailOutputBoundary confirmEmailPresenter, VerificationService verificationService,
                                  PendingRegistration pendingRegistration, UserDataAccessInterface userDataAccessObject,
                                  UserFactory userFactory, UserSession userSession) {
        this.confirmEmailPresenter = confirmEmailPresenter;
        this.verificationService = verificationService;
        this.pendingRegistration = pendingRegistration;
        this.userDataAccessObject = userDataAccessObject;
        this.userFactory = userFactory;
        this.userSession = userSession;
    }
    public void execute(ConfirmEmailInputData confirmEmailInputData){

        if(verificationService.verifyCode(confirmEmailInputData.getCode())) {
            switch(verificationService.getPurpose()){
                case REGISTER:
                    User newUser = userFactory.create(
                            pendingRegistration.getUserID(),
                            pendingRegistration.getUsername(),
                            pendingRegistration.getPasswordHash(),
                            pendingRegistration.getEmail(),
                            pendingRegistration.getSalt()
                    );
                    userSession.setCurrentUser(newUser);
                    userDataAccessObject.saveUser(newUser);
                    confirmEmailPresenter.completeRegistration();
                    case FORGOT_PASSWORD:
                        confirmEmailPresenter.completeForgotPassword();
            }
            return;
        }
        confirmEmailPresenter.prepareMessage(new ConfirmEmailOutputData("Incorrect Code. Please try again."));
    }

    public void resendCode(){
        try {
            verificationService.sendCode(pendingRegistration.getEmail());
        }
        catch (IllegalStateException e){
            confirmEmailPresenter.prepareMessage(new ConfirmEmailOutputData("An unexpected error occurred. Please try again."));
            return;
        }
        confirmEmailPresenter.prepareMessage(new ConfirmEmailOutputData("Email has been resent"));
    }

    public void cancel(){
        switch(verificationService.getPurpose()){
            case FORGOT_PASSWORD:
                confirmEmailPresenter.switchToForgotPasswordView();
                break;
            case REGISTER:
                pendingRegistration.clear();
                confirmEmailPresenter.switchToRegisterView();
                break;
        }
    }
}
