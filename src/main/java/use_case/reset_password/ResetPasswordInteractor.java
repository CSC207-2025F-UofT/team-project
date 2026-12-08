package use_case.reset_password;

import interface_adapter.data_access.UserDataAccessObject;
import use_case.UserSession;
import use_case.data_access.UserDataAccessInterface;
import use_case.password_hasher.PasswordHasher;

public class ResetPasswordInteractor implements ResetPasswordInputBoundary{

    private final ResetPasswordOutputBoundary resetPasswordPresenter;
    private final PasswordHasher passwordHasher;
    private final UserDataAccessInterface userDataAccessObject;
    private final UserSession userSession;

    public ResetPasswordInteractor(ResetPasswordOutputBoundary resetPasswordPresenter, PasswordHasher passwordHasher,
                                   UserDataAccessInterface userDataAccessObject, UserSession userSession) {
        this.resetPasswordPresenter = resetPasswordPresenter;
        this.passwordHasher = passwordHasher;
        this.userDataAccessObject = userDataAccessObject;
        this.userSession = userSession;
    }

    @Override
    public void execute(ResetPasswordInputData resetPasswordInputData) {
        if(!passwordMatches(resetPasswordInputData.getPassword(), resetPasswordInputData.getConfirmPassword())) {
            resetPasswordPresenter.prepareMessage(new ResetPasswordOutputData("Passwords do not match."));
            return;
        }
        if(!passwordValid(resetPasswordInputData.getPassword())) {
            resetPasswordPresenter.prepareMessage(new ResetPasswordOutputData("Password must be at least 8 characters long."));
            return;
        }
        if(resetPasswordInputData.getPassword().equals(resetPasswordInputData.getConfirmPassword())) {
            String salt = passwordHasher.generateSalt();
            String passwordHash = passwordHasher.hash(resetPasswordInputData.getPassword(), salt);
            userDataAccessObject.changePassword(userSession.getCurrentUser(), passwordHash, salt);
            ResetPasswordOutputData resetPasswordOutputData = new ResetPasswordOutputData(
                    "Password has been successfully changed. Please log in.");
            resetPasswordPresenter.prepareMessage(resetPasswordOutputData);
            resetPasswordPresenter.prepareSuccessView();
            return;
        }
        resetPasswordPresenter.prepareMessage(new ResetPasswordOutputData("Something went wrong. Please try again."));
    }

    private boolean passwordMatches(String password, String confirmPassword){
        return password.equals(confirmPassword);
    }

    private boolean passwordValid(String password){
        return password.length() >= 8;
    }
}
