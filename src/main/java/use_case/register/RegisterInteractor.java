package use_case.register;

import use_case.UserSession;
import use_case.data_access.UserDataAccessInterface;
import use_case.password_hasher.PasswordHasher;
import use_case.userid_hasher.UserIDHasher;
import use_case.verification.VerificationService;

public class RegisterInteractor implements RegisterInputBoundary{

    private final RegisterOutputBoundary registerPresenter;
    private final VerificationService verificationService;
    private final PendingRegistration pendingRegistration;
    private final PasswordHasher passwordHasher;
    private final UserIDHasher userIDHasher;
    private final UserDataAccessInterface userDataAccessObject;

    public RegisterInteractor(RegisterOutputBoundary registerPresenter, VerificationService verificationService,
                              PendingRegistration pendingRegistration, PasswordHasher passwordHasher,
                              UserIDHasher userIDHasher, UserDataAccessInterface userDataAccessObject) {
        this.registerPresenter = registerPresenter;
        this.verificationService = verificationService;
        this.pendingRegistration = pendingRegistration;
        this.passwordHasher = passwordHasher;
        this.userIDHasher = userIDHasher;
        this.userDataAccessObject = userDataAccessObject;
    }

    public void execute(RegisterInputData registerInputData) {
        if(registerInputData.getUsername().isBlank() || registerInputData.getPassword().isBlank() ||
                registerInputData.getEmail().isBlank() || registerInputData.getConfirmPassword().isBlank()){
            registerPresenter.prepareFailView(new RegisterOutputData("Fields cannot be empty. Please fill in the empty boxes."));
            return;
        }

        if(!emailValid(registerInputData.getEmail())){
            registerPresenter.prepareFailView(new RegisterOutputData("Invalid email address. Please ensure you entered a valid email."));
            return;
        }

        if(emailExists(registerInputData.getEmail())){
            registerPresenter.prepareFailView(new RegisterOutputData("A user with this email already exists. Please log in. " +
                    "Reset your password if you forgot it."));
            return;
        }
        if(userExists(registerInputData.getUsername())){
            registerPresenter.prepareFailView(new RegisterOutputData("Username already exists. Please choose a different username."));
            return;
        }

        if(!passwordValid(registerInputData.getPassword())){
            registerPresenter.prepareFailView(new RegisterOutputData("Password must be at least 8 characters long."));
            return;
        }

        if(!passwordMatches(registerInputData.getPassword(), registerInputData.getConfirmPassword())){
            registerPresenter.prepareFailView(new RegisterOutputData("Passwords do not match."));
            return;
        }

        try {
            verificationService.generateCode();
            verificationService.sendCode(registerInputData.getEmail());
            String salt = passwordHasher.generateSalt();
            String passwordHash = passwordHasher.hash(registerInputData.getPassword(), salt);
            String userID = userIDHasher.hash(registerInputData.getUsername(), salt);
            pendingRegistration.setData(registerInputData.getEmail(), registerInputData.getUsername(), salt,
                    passwordHash, userID);
            verificationService.setPurpose(VerificationService.ConfirmationPurpose.REGISTER);
            registerPresenter.prepareSuccessView();
        }
        catch(IllegalStateException e){
            registerPresenter.prepareFailView(new RegisterOutputData("An unexpected error has occurred. Please try again."));
        }
    }

    private boolean userExists(String username){
        return userDataAccessObject.checkUsernameExist(username);
    }

    private boolean emailExists(String email){
        return userDataAccessObject.checkEmailExist(email);
    }

    private boolean passwordValid(String password){
        return password.length() >= 8;
    }

    private boolean passwordMatches(String password, String confirmPassword){
        return password.equals(confirmPassword);
    }

    private boolean emailValid(String email){
        String[] parts = email.split("@", -1);
        if(parts.length < 2) return false;
        String localPart = parts[0];
        String[] domainPart = parts[1].split("\\.", -1);

        if(localPart.isBlank())
            return false;
        for(String domain : domainPart){
            if(domain.isBlank())
                return false;
        }

        return true;
    }

    public void switchToLoginView(){
        registerPresenter.switchToLoginView();
    }
}
