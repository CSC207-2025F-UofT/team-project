
package use_case.register;

import data_access.InMemoryUserDataAccessObject;
import data_access.PasswordHasher;
import entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RegisterInteractorTest {

    private RegisterInteractor interactor;
    private InMemoryUserDataAccessObject dataAccess;
    private PasswordHasher hasher;

    private RegisterOutputData successData;
    private String errorMessage;

    @BeforeEach
    void setUp() {
        dataAccess = new InMemoryUserDataAccessObject();
        hasher = new PasswordHasher();

        RegisterOutputBoundary presenter =
                new RegisterOutputBoundary() {

                    @Override
                    public void prepareSuccessView(
                            RegisterOutputData outputData) {
                        successData = outputData;
                    }

                    @Override
                    public void prepareFailView(String message) {
                        errorMessage = message;
                    }
                };

        interactor = new RegisterInteractor(
                dataAccess, presenter, hasher);
    }

    @Test
    void successfulRegistration() {
        interactor.execute(new RegisterInputData(
                "testuser", "Test12345", "Test12345"));

        assertNotNull(successData);
        assertEquals("testuser", successData.getUsername());
        assertTrue(dataAccess.existsByName("testuser"));
        assertNull(errorMessage);

        User user = dataAccess.getUser("testuser");

        assertNotNull(user.getUserId());
        assertNotEquals("Test12345", user.getPasswordHash());
        assertTrue(hasher.verify(
                "Test12345", user.getPasswordHash()));
    }

    @Test
    void duplicateUsername() {
        dataAccess.save(new User(
                "user-1", "testuser",
                hasher.hash("Test12345")));

        interactor.execute(new RegisterInputData(
                "testuser", "Test12345", "Test12345"));

        assertNull(successData);
        assertEquals("Username already exists.", errorMessage);
    }

    @Test
    void shortPassword() {
        interactor.execute(new RegisterInputData(
                "testuser", "123", "123"));

        assertNull(successData);
        assertEquals(
                "Password must contain at least 8 characters.",
                errorMessage);
        assertFalse(dataAccess.existsByName("testuser"));
    }

    @Test
    void mismatchedPasswords() {
        interactor.execute(new RegisterInputData(
                "testuser", "Test12345", "Different123"));

        assertNull(successData);
        assertEquals("Passwords do not match.", errorMessage);
        assertFalse(dataAccess.existsByName("testuser"));
    }

    @Test
    void emptyUsername() {
        interactor.execute(new RegisterInputData(
                "", "Test12345", "Test12345"));

        assertNull(successData);
        assertEquals("Username is required.", errorMessage);
    }
}
