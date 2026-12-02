package use_case.authentication;

import data_access.InMemoryUserDataAccessObject;
import data_access.InMemoryUserSession;
import entity.User;
import use_case.login.LoginInputData;
import use_case.login.LoginInteractor;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;
import use_case.logout.LogoutInteractor;
import use_case.logout.LogoutOutputBoundary;
import data_access.Pbkdf2PasswordHasher;

/**
 * Manual checks for login and logout.
 */
public class LoginLogoutManualTest {

    public static void main(String[] args) {
        InMemoryUserDataAccessObject users =
                new InMemoryUserDataAccessObject();
        InMemoryUserSession session = new InMemoryUserSession();
        TestPresenter presenter = new TestPresenter();


        // Test double: checks the login flow, not real password hashing.
        Pbkdf2PasswordHasher hasher = new Pbkdf2PasswordHasher();

        User user = new User(
                "test-user",
                "Elya",
                "elya@example.com",
                hasher.hash("correct-password"));
        users.save(user);

        LoginInteractor login = new LoginInteractor(
                users, hasher, session, presenter);

        LogoutInteractor logout =
                new LogoutInteractor(session, presenter);


        login.execute(new LoginInputData("", ""));
        check(!presenter.success, "Empty input is rejected");
        check(session.getCurrentUser() == null,
                "Failed login does not start a session");

        login.execute(new LoginInputData(
                "unknown@example.com", "correct-password"));
        check(!presenter.success, "Unknown account is rejected");

        login.execute(new LoginInputData(
                "elya@example.com", "wrong-password"));
        check(!presenter.success, "Wrong password is rejected");

        login.execute(new LoginInputData(
                " ELYA@example.com ", "correct-password"));
        check(presenter.success, "Correct credentials allow login");
        check(session.getCurrentUser() == user,
                "Session contains the correct user");
        check("test-user".equals(presenter.loginData.getUserId()),
                "Login returns the correct user ID");

        login.execute(new LoginInputData(
                "elya@example.com", "correct-password"));
        check(!presenter.success, "Repeated login is rejected");
        check(session.getCurrentUser() == user,
                "Repeated login preserves the current session");

        logout.execute();
        check(presenter.success, "Logout succeeds");
        check(session.getCurrentUser() == null,
                "Logout clears the session");
        check(users.findByEmail("elya@example.com") == user,
                "Logout does not delete the account");

        logout.execute();
        check(!presenter.success, "Logout without a session is rejected");

        System.out.println("All login/logout checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("FAIL: " + message);
        }
        System.out.println("PASS: " + message);
    }

    private static class TestPresenter
            implements LoginOutputBoundary, LogoutOutputBoundary {

        private boolean success;
        private LoginOutputData loginData;

        @Override
        public void prepareSuccessView(LoginOutputData outputData) {
            success = true;
            loginData = outputData;
        }

        @Override
        public void prepareSuccessView() {
            success = true;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            success = false;
        }
    }
}