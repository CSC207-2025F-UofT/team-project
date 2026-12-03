
package use_case.login;

import data_access.InMemoryUserDataAccessObject;
import data_access.PasswordHasher;
import entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginInteractorTest {

    private LoginInteractor interactor;
    private LoginOutputData successData;
    private String errorMessage;

    @BeforeEach
    void setUp() {
        InMemoryUserDataAccessObject dataAccess =
                new InMemoryUserDataAccessObject();

        PasswordHasher hasher = new PasswordHasher();

        dataAccess.save(new User(
                "user-1",
                "testuser",
                hasher.hash("Test12345")));

        LoginOutputBoundary presenter = new LoginOutputBoundary() {
            @Override
            public void prepareSuccessView(LoginOutputData outputData) {
                successData = outputData;
            }

            @Override
            public void prepareFailView(String message) {
                errorMessage = message;
            }
        };

        interactor = new LoginInteractor(
                dataAccess, presenter, hasher);
    }

    @Test
    void successfulLogin() {
        interactor.execute(
                new LoginInputData("testuser", "Test12345"));

        assertNotNull(successData);
        assertEquals("testuser", successData.getUsername());
        assertEquals("user-1", successData.getUserId());
        assertNull(errorMessage);
    }

    @Test
    void incorrectPassword() {
        interactor.execute(
                new LoginInputData("testuser", "WrongPassword"));

        assertNull(successData);
        assertEquals("Invalid username or password.", errorMessage);
    }

    @Test
    void nonexistentUser() {
        interactor.execute(
                new LoginInputData("unknown", "Test12345"));

        assertNull(successData);
        assertEquals("Invalid username or password.", errorMessage);
    }

    @Test
    void emptyUsername() {
        interactor.execute(
                new LoginInputData("", "Test12345"));

        assertNull(successData);
        assertEquals("Username and password are required.",
                errorMessage);
    }

    @Test
    void emptyPassword() {
        interactor.execute(
                new LoginInputData("testuser", ""));

        assertNull(successData);
        assertEquals("Username and password are required.",
                errorMessage);
    }
}
