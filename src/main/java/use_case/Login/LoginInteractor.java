package use_case.Login;
import entities.User;

/**
 * Validates login credentials and updates the active user session
 */
public class LoginInteractor implements LoginInputBoundary{
    private final LoginUserDataAccessInterface userDataAccessObject;
    private final LoginOutputBoundary loginPresenter;

    /**
     * Creates a LoginInteractor with the dependencies required for its operation
     *
     * @param userDataAccessInterface the user account data access interface
     * @param loginOutputBoundary the output boundary for the Login Use Case
     */
    public LoginInteractor(LoginUserDataAccessInterface userDataAccessInterface,
                           LoginOutputBoundary loginOutputBoundary){
        this.userDataAccessObject = userDataAccessInterface;
        this.loginPresenter = loginOutputBoundary;
    }

    /**
     * Executes the Login Use Case
     * @param loginInputData the credentials submitted for login
     */
    @Override
    public void execute(LoginInputData loginInputData){
        final String username = loginInputData.getUsername();
        final String password = loginInputData.getPassword();

        if(!userDataAccessObject.existByName(username)){
            loginPresenter.prepareFailView(username + "Account doesn't exist");
        } else{
            if (!userDataAccessObject.checkPassword(username, password)) {
                loginPresenter.prepareFailView("Incorrect password. Try again!");
            } else{
                final User user = userDataAccessObject.get(loginInputData.getUsername());
                userDataAccessObject.setCurrentUsername(username);

                final LoginOutputData loginOutputData = new LoginOutputData(user.getName());
                loginPresenter.prepareSuccessView(loginOutputData);
            }
        }
    }

}
