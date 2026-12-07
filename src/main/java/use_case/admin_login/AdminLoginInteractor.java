package use_case.admin_login;

public class AdminLoginInteractor
        implements AdminLoginInputBoundary {

    private final AdminLoginDataAccessInterface dataAccess;
    private final AdminLoginOutputBoundary presenter;

    public AdminLoginInteractor(
            AdminLoginDataAccessInterface dataAccess,
            AdminLoginOutputBoundary presenter) {

        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(AdminLoginInputData inputData) {

        final String token = inputData.getPassword();

        if (token == null || token.isBlank()) {

            presenter.prepareFailView(
                    "Please enter the admin access token.");
            return;
        }

        try {

            if (dataAccess.authenticate(token)) {

                presenter.prepareSuccessView();

            } else {

                presenter.prepareFailView(
                        "Incorrect admin access token.");
            }

        } catch (RuntimeException e) {

            e.printStackTrace();

            presenter.prepareFailView(
                    "Admin authentication is unavailable.");
        }
    }
}