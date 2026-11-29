package use_case.register;

import use_case.verification.VerificationService;

public class RegisterInteractor implements RegisterInputBoundary{

    private final RegisterOutputBoundary presenter;
    private final VerificationService verificationService;

    public RegisterInteractor(RegisterOutputBoundary presenter, VerificationService verificationService) {
        this.presenter = presenter;
        this.verificationService = verificationService;
    }

    public void execute(RegisterInputData registerInputData) {
        if(registerInputData.getUsername().isBlank() || registerInputData.getPassword().isBlank() ||
                registerInputData.getEmail().isBlank() || registerInputData.getConfirmPassword().isBlank()){
            presenter.prepareFailView("Fields cannot be empty. Please fill in the empty boxes.");
            return;
        }

        if(!emailValid(registerInputData.getEmail())){
            presenter.prepareFailView("Invalid email address. Please ensure you entered a valid email.");
            return;
        }

        if(emailExists(registerInputData.getEmail())){
            presenter.prepareFailView("A user with this email already exists. Please log in. " +
                    "Reset your password if you forgot it.");
            return;
        }
        if(userExists(registerInputData.getUsername())){
            presenter.prepareFailView("Username already exists. Please choose a different username.");
            return;
        }

        if(!passwordValid(registerInputData.getPassword())){
            presenter.prepareFailView("Password must be at least 8 characters long.");
            return;
        }

        if(!passwordMatches(registerInputData.getPassword(), registerInputData.getConfirmPassword())){
            presenter.prepareFailView("Passwords do not match.");
            return;
        }

        verificationService.sendCode(registerInputData.getEmail());
        presenter.prepareSuccessView();
    }

    private boolean userExists(String username){
        //need to implement with DAO
        return false;
    }

    private boolean emailExists(String email){
        //need to implement with DAO
        return false;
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

    public void switchToLoginView(){}
}
