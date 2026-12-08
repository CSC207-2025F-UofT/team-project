package use_case.login;

import entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import support.AccountTestData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class LoginInteractorTest {
    private final AccountTestData.Users users = new AccountTestData.Users();
    private String error;
    private String loggedIn;
    private final LoginInteractor interactor = new LoginInteractor(users, new LoginOutputBoundary() {
        public void prepareSuccessView(LoginOutputData data) {
            loggedIn = data.getUsername();
        }

        public void prepareFailView(String message) {
            error = message;
        }
    }, AccountTestData.PASSWORDS);

    @BeforeEach
    void account() {
        users.save(new User("William", "test:example-pass"));
    }

    @Test
    void successfulLoginStartsSession() {
        interactor.execute(new LoginInputData(" William ", "example-pass"));
        assertEquals("William", users.getCurrentUsername());
        assertEquals("William", loggedIn);
        assertNull(error);
    }

    @Test
    void incorrectPasswordDoesNotKeepAnOldSession() {
        users.setCurrentUsername("old-user");
        interactor.execute(new LoginInputData("William", "wrong-pass"));
        assertNull(users.getCurrentUsername());
        assertNull(loggedIn);
        assertNotNull(error);
    }

    @Test
    void missingAccountFails() {
        interactor.execute(new LoginInputData("Unknown", "example-pass"));
        assertNotNull(error);
        assertNull(loggedIn);
    }

    @Test
    void blankFieldsFail() {
        interactor.execute(new LoginInputData(" ", ""));
        assertNotNull(error);
        assertNull(users.getCurrentUsername());
    }

    @Test
    void nullFieldsFail() {
        interactor.execute(new LoginInputData(null, null));
        assertNotNull(error);
        assertNull(users.getCurrentUsername());
    }

    @Test
    void storageFailureBecomesAUserFacingFailure() {
        users.failRead = true;
        interactor.execute(new LoginInputData("William", "example-pass"));
        assertNotNull(error);
        assertNull(loggedIn);
        assertNull(users.getCurrentUsername());
    }
}
