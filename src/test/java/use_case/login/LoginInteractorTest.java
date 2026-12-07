
package use_case.login;

import data_access.UserDataAccess;
import data_access.SecurePasswordHasher;
import entity.user.User;
import entity.user.UserSession;
import use_case.sign_up.PasswordHasher;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class LoginInteractorTest {

    @TempDir
    Path tempDir;

    private UserDataAccess userDataAccess;
    private PasswordHasher passwordHasher;
    private UserSession userSession;
    private TestPresenter presenter;
    private LoginInteractor interactor;

    @BeforeEach
    void setup() {
        userDataAccess = new UserDataAccess(
                tempDir.resolve("users.json").toString());

        passwordHasher = new SecurePasswordHasher();
        userSession = new UserSession();
        presenter = new TestPresenter();

        interactor = new LoginInteractor(
                userDataAccess,
                presenter,
                passwordHasher,
                userSession
        );

        User user = new User(
                "123",
                "Sheep",
                passwordHasher.hash("sheep112"),
                "Carmen",
                "M5S1A1",
                "CA"
        );

        userDataAccess.save(user);
    }

    private static class TestPresenter
            implements LoginOutputBoundary {

        private LoginOutputData outputData;
        private String error;

        @Override
        public void prepareSuccessView(
                LoginOutputData outputData) {
            this.outputData = outputData;
            this.error = null;
        }

        @Override
        public void prepareFailView(String error) {
            this.error = error;
            this.outputData = null;
        }
    }

    @Test
    void testSuccessfulLogin() {
        interactor.execute(
                new LoginInputData("Sheep", "sheep112"));

        assertNotNull(presenter.outputData);
        assertNull(presenter.error);
        assertEquals("Sheep",
                presenter.outputData.getUsername());
    }

    @Test
    void testIncorrectPassword() {
        interactor.execute(
                new LoginInputData("Sheep", "wrongPassword"));

        assertEquals("Invalid username or password.",
                presenter.error);
        assertNull(presenter.outputData);
        assertFalse(userSession.isLoggedIn());
    }

    @Test
    void testUnregisteredUsername() {
        interactor.execute(
                new LoginInputData("unknownUser", "sheep112"));

        assertEquals("Invalid username or password.",
                presenter.error);
        assertNull(presenter.outputData);
        assertFalse(userSession.isLoggedIn());
    }

    @Test
    void testMissingUsername() {
        interactor.execute(
                new LoginInputData("", "sheep112"));

        assertEquals("Please complete all required fields.",
                presenter.error);
        assertNull(presenter.outputData);
        assertFalse(userSession.isLoggedIn());
    }

    @Test
    void testMissingPassword() {
        interactor.execute(
                new LoginInputData("Sheep", ""));

        assertEquals("Please complete all required fields.",
                presenter.error);
        assertNull(presenter.outputData);
        assertFalse(userSession.isLoggedIn());
    }

    @Test
    void testNullUsername() {
        interactor.execute(
                new LoginInputData(null, "sheep112"));

        assertNotNull(presenter.error);
        assertNull(presenter.outputData);
        assertFalse(userSession.isLoggedIn());
    }

    @Test
    void testNullPassword() {
        interactor.execute(
                new LoginInputData("Sheep", null));

        assertNotNull(presenter.error);
        assertNull(presenter.outputData);
        assertFalse(userSession.isLoggedIn());
    }

    @Test
    void testBlankUsername() {
        interactor.execute(
                new LoginInputData("   ", "sheep112"));

        assertNotNull(presenter.error);
        assertNull(presenter.outputData);
        assertFalse(userSession.isLoggedIn());
    }

    @Test
    void testBlankPassword() {
        interactor.execute(
                new LoginInputData("Sheep", "   "));

        assertNotNull(presenter.error);
        assertNull(presenter.outputData);
        assertFalse(userSession.isLoggedIn());
    }

    @Test
    void testUsernameNormalization() {
        interactor.execute(
                new LoginInputData("  Sheep  ", "sheep112"));

        assertNotNull(presenter.outputData);
        assertNull(presenter.error);
        assertEquals("Sheep",
                userSession.getCurrentUsername());
    }

    @Test
    void testSessionInitialization() {
        assertFalse(userSession.isLoggedIn());

        interactor.execute(
                new LoginInputData("Sheep", "sheep112"));

        assertTrue(userSession.isLoggedIn());
        assertEquals("Sheep",
                userSession.getCurrentUsername());
    }

    @Test
    void testReturnedUserInformation() {
        interactor.execute(
                new LoginInputData("Sheep", "sheep112"));

        assertNotNull(presenter.outputData);

        assertEquals("123",
                presenter.outputData.getUserId());
        assertEquals("Sheep",
                presenter.outputData.getUsername());
        assertEquals("Carmen",
                presenter.outputData.getName());
        assertEquals("M5S1A1",
                presenter.outputData.getZipCode());
        assertEquals("CA",
                presenter.outputData.getCountryCode());
    }

    @Test
    void testLoginAfterRestart() {
        UserDataAccess reopenedDatabase =
                new UserDataAccess(
                        tempDir.resolve("users.json").toString());

        UserSession newSession = new UserSession();
        TestPresenter newPresenter = new TestPresenter();

        LoginInteractor newInteractor =
                new LoginInteractor(
                        reopenedDatabase,
                        newPresenter,
                        passwordHasher,
                        newSession
                );

        newInteractor.execute(
                new LoginInputData("Sheep", "sheep112"));

        assertNotNull(newPresenter.outputData);
        assertNull(newPresenter.error);
        assertTrue(newSession.isLoggedIn());
        assertEquals("Sheep",
                newSession.getCurrentUsername());
    }

    @Test
    void testSuccessfulLoginAfterFailedAttempt() {
        interactor.execute(
                new LoginInputData("Sheep", "incorrect"));

        assertNotNull(presenter.error);
        assertFalse(userSession.isLoggedIn());

        interactor.execute(
                new LoginInputData("Sheep", "sheep112"));

        assertNotNull(presenter.outputData);
        assertTrue(userSession.isLoggedIn());
        assertEquals("Sheep",
                userSession.getCurrentUsername());
    }

    @Test
    void testMalformedStoredPasswordHash() {
        User invalidUser = new User(
                "456",
                "invalidUser",
                "invalidHash",
                "Test User",
                "M5S1A1",
                "CA"
        );

        userDataAccess.save(invalidUser);

        assertDoesNotThrow(() ->
                interactor.execute(
                        new LoginInputData(
                                "invalidUser", "sheep112")));

        assertNotNull(presenter.error);
        assertNull(presenter.outputData);
        assertFalse(userSession.isLoggedIn());
    }
}
