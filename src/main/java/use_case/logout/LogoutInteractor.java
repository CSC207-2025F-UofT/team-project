package use_case.logout;

public class LogoutInteractor implements LogoutInputBoundary{
    private LogoutOutputBoundary logoutPresenter;

    public LogoutInteractor(LogoutOutputBoundary logoutPresenter) {
        this.logoutPresenter = logoutPresenter;
    }

    public void execute() {
        logoutPresenter.prepareView();
    }

}
