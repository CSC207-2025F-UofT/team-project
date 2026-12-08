package use_case.forgot_password;

import entity.User;
import use_case.UserSession;
import use_case.data_access.UserDataAccessInterface;
import use_case.verification.VerificationService;

public class ForgotPasswordInteractor implements ForgotPasswordInputBoundary{

    private final ForgotPasswordOutputBoundary forgotPasswordPresenter;
    private final UserDataAccessInterface userDataAccessObject;
    private final VerificationService verificationService;
    private final UserSession userSession;

    public ForgotPasswordInteractor(ForgotPasswordOutputBoundary forgotPasswordPresenter,
                                    UserDataAccessInterface userDataAccessObject,
                                    VerificationService verificationService, UserSession userSession) {
        this.forgotPasswordPresenter = forgotPasswordPresenter;
        this.userDataAccessObject = userDataAccessObject;
        this.verificationService = verificationService;
        this.userSession = userSession;
    }
    public void execute(ForgotPasswordInputData forgotPasswordInputData) {
        String usernameOrEmail = forgotPasswordInputData.getUsernameOrEmail();
        if(userDataAccessObject.checkUsernameExist(usernameOrEmail)||userDataAccessObject.checkEmailExist(usernameOrEmail)){
            verificationService.generateCode();
            String email = userDataAccessObject.retrieveUserByUsernameOrEmail(usernameOrEmail).getEmail();
            verificationService.sendCode(email);
            User user = userDataAccessObject.retrieveUserByUsernameOrEmail(usernameOrEmail);
            userSession.setCurrentUser(user);
            verificationService.setPurpose(VerificationService.ConfirmationPurpose.FORGOT_PASSWORD);
            forgotPasswordPresenter.prepareSuccessView();
            return;
        }
        ForgotPasswordOutputData forgotPasswordOutputData = new ForgotPasswordOutputData(
                "The username/email you have entered is not a valid user. Please try again."
        );
        forgotPasswordPresenter.prepareMessage(forgotPasswordOutputData);
    }

    public void switchToLoginView() {
        forgotPasswordPresenter.switchToLoginView();
    }
}
