package use_case.login;

import entity.Cuber;

public class LoginInteractor implements LoginInputBoundary {
    private static final String INVALID = "Invalid username or password.";

    private final LoginUserDataAccessInterface userDataAccess;
    private final LoginOutputBoundary presenter;

    public LoginInteractor(LoginUserDataAccessInterface userDataAccess,
                           LoginOutputBoundary presenter) {
        this.userDataAccess = userDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(LoginInputData inputData) {
        String username = inputData.getUsername();

        if (!userDataAccess.existsByName(username)) {
            presenter.prepareFailView(INVALID);
            return;
        }

        Cuber cuber = userDataAccess.get(username);
        if (!cuber.getPassword().equals(inputData.getPassword())) {
            presenter.prepareFailView(INVALID);
            return;
        }

        String name = cuber.getName();
        userDataAccess.setCurrentUsername(name);
        presenter.prepareSuccessView(new LoginOutputData(name));
    }

    @Override
    public void switchToSignupView() {
        presenter.switchToSignupView();
    }
}
