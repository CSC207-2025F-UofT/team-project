
package use_case.profile;

import data_access.UserDataAccess;
import entity.user.User;
import entity.user.UserSession;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class ProfileInteractorTest {

    @TempDir
    Path tempDir;

    private UserDataAccess userDataAccess;
    private UserSession userSession;
    private TestPresenter presenter;
    private ProfileInteractor interactor;

    @BeforeEach
    void setup() {
        userDataAccess = new UserDataAccess(
                tempDir.resolve("users.json").toString());

        userSession = new UserSession();
        presenter = new TestPresenter();

        User user = new User(
                "123", "Sheep", "testHash",
                "Carmen", "M5S1A1", "CA"
        );

        userDataAccess.save(user);
        userSession.login("Sheep");

        interactor = new ProfileInteractor(
                userDataAccess,
                presenter,
                userSession,
                (zip, country) -> true
        );
    }

    private static class TestPresenter
            implements ProfileOutputBoundary {

        private ProfileOutputData outputData;
        private String error;
        private boolean loggedOut;

        @Override
        public void prepareProfileView(
                ProfileOutputData outputData) {
            this.outputData = outputData;
        }

        @Override
        public void prepareSuccessView(
                ProfileOutputData outputData) {
            this.outputData = outputData;
        }

        @Override
        public void prepareFailView(String error) {
            this.error = error;
        }

        @Override
        public void prepareLogoutView() {
            loggedOut = true;
        }
    }

    @Test
    void testLoadProfile() {
        interactor.loadProfile();

        assertNotNull(presenter.outputData);
        assertNull(presenter.error);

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
    void testSuccessfulUpdate() {
        interactor.execute(new ProfileInputData(
                "Updated Name", "10001", "US"));

        assertNotNull(presenter.outputData);
        assertNull(presenter.error);

        User user = userDataAccess.getUser("Sheep");

        assertNotNull(user);
        assertEquals("Updated Name", user.getName());
        assertEquals("10001", user.getZipCode());
        assertEquals("US", user.getCountryCode());
    }

    @Test
    void testCredentialsPreserved() {
        interactor.execute(new ProfileInputData(
                "Updated Name", "10001", "US"));

        assertNotNull(presenter.outputData);

        User user = userDataAccess.getUser("Sheep");

        assertNotNull(user);
        assertEquals("123", user.getId());
        assertEquals("Sheep", user.getUsername());
        assertEquals("testHash", user.getPasswordH());
    }

    @Test
    void testMissingName() {
        interactor.execute(new ProfileInputData(
                "", "M5S1A1", "CA"));

        assertNotNull(presenter.error);
        assertNull(presenter.outputData);
    }

    @Test
    void testMissingZipCode() {
        interactor.execute(new ProfileInputData(
                "Carmen", "", "CA"));

        assertNotNull(presenter.error);
        assertNull(presenter.outputData);
    }

    @Test
    void testMissingCountryCode() {
        interactor.execute(new ProfileInputData(
                "Carmen", "M5S1A1", ""));

        assertNotNull(presenter.error);
        assertNull(presenter.outputData);
    }

    @Test
    void testInvalidCountryCode() {
        interactor.execute(new ProfileInputData(
                "Carmen", "M5S1A1", "CANADA"));

        assertNotNull(presenter.error);
        assertNull(presenter.outputData);
    }

    @Test
    void testZipCodeWithSpaces() {
        interactor.execute(new ProfileInputData(
                "Carmen", "M5S 1A1", "CA"));

        assertNotNull(presenter.error);
        assertNull(presenter.outputData);
    }

    @Test
    void testInvalidLocation() {
        interactor = new ProfileInteractor(
                userDataAccess,
                presenter,
                userSession,
                (zip, country) -> false
        );

        interactor.execute(new ProfileInputData(
                "Updated Name", "INVALID", "CA"));

        assertNotNull(presenter.error);
        assertNull(presenter.outputData);

        User user = userDataAccess.getUser("Sheep");

        assertEquals("Carmen", user.getName());
        assertEquals("M5S1A1", user.getZipCode());
        assertEquals("CA", user.getCountryCode());
    }

    @Test
    void testMismatchedPostalAndCountryCode() {
        interactor = new ProfileInteractor(
                userDataAccess,
                presenter,
                userSession,
                (zip, country) ->
                        zip.equals("10001") && country.equals("US")
        );

        interactor.execute(new ProfileInputData(
                "Carmen", "10001", "CA"));

        assertNotNull(presenter.error);
        assertNull(presenter.outputData);
    }

    @Test
    void testInputNormalization() {
        interactor = new ProfileInteractor(
                userDataAccess,
                presenter,
                userSession,
                (zip, country) ->
                        zip.equals("M5S1A1") && country.equals("CA")
        );

        interactor.execute(new ProfileInputData(
                " Carmen ", "m5s1a1", "ca"));

        assertNotNull(presenter.outputData);
        assertNull(presenter.error);

        User user = userDataAccess.getUser("Sheep");

        assertEquals("Carmen", user.getName());
        assertEquals("M5S1A1", user.getZipCode());
        assertEquals("CA", user.getCountryCode());
    }

    @Test
    void testPersistence() {
        interactor.execute(new ProfileInputData(
                "Updated Name", "10001", "US"));

        assertNotNull(presenter.outputData);

        UserDataAccess reopenedDatabase =
                new UserDataAccess(
                        tempDir.resolve("users.json").toString());

        User user = reopenedDatabase.getUser("Sheep");

        assertNotNull(user);
        assertEquals("Updated Name", user.getName());
        assertEquals("10001", user.getZipCode());
        assertEquals("US", user.getCountryCode());
        assertEquals("testHash", user.getPasswordH());
    }

    @Test
    void testLoadWithoutSession() {
        userSession.logout();

        interactor.loadProfile();

        assertNotNull(presenter.error);
        assertNull(presenter.outputData);
    }

    @Test
    void testUpdateWithoutSession() {
        userSession.logout();

        interactor.execute(new ProfileInputData(
                "Updated Name", "10001", "US"));

        assertNotNull(presenter.error);
        assertNull(presenter.outputData);

        assertEquals("Carmen",
                userDataAccess.getUser("Sheep").getName());
    }

    @Test
    void testUserNotFound() {
        userSession.login("unknownUser");

        interactor.loadProfile();

        assertNotNull(presenter.error);
        assertNull(presenter.outputData);
    }

    @Test
    void testUpdateUserNotFound() {
        userSession.login("unknownUser");

        interactor.execute(new ProfileInputData(
                "Updated Name", "10001", "US"));

        assertNotNull(presenter.error);
        assertNull(presenter.outputData);
    }

    @Test
    void testLogout() {
        interactor.logout();

        assertFalse(userSession.isLoggedIn());
        assertNull(userSession.getCurrentUsername());
        assertTrue(presenter.loggedOut);
    }

    @Test
    void testSessionPreservedAfterUpdate() {
        interactor.execute(new ProfileInputData(
                "Updated Name", "10001", "US"));

        assertNotNull(presenter.outputData);
        assertTrue(userSession.isLoggedIn());
        assertEquals("Sheep",
                userSession.getCurrentUsername());
    }

    @Test
    void testInvalidUpdateDoesNotOverwriteUser() {
        interactor.execute(new ProfileInputData(
                "", "10001", "US"));

        assertNotNull(presenter.error);
        assertNull(presenter.outputData);

        User user = userDataAccess.getUser("Sheep");

        assertEquals("Carmen", user.getName());
        assertEquals("M5S1A1", user.getZipCode());
        assertEquals("CA", user.getCountryCode());
    }

    @Test
    void testDatabaseFailure() {
        ProfileAccessInterface failingDatabase =
                new ProfileAccessInterface() {

                    @Override
                    public User getUser(String username) {
                        return userDataAccess.getUser(username);
                    }

                    @Override
                    public void save(User user) {
                        throw new IllegalStateException(
                                "Unable to save user.");
                    }
                };

        interactor = new ProfileInteractor(
                failingDatabase,
                presenter,
                userSession,
                (zip, country) -> true
        );

        assertDoesNotThrow(() ->
                interactor.execute(new ProfileInputData(
                        "Updated Name", "10001", "US")));

        assertNotNull(presenter.error);
        assertNull(presenter.outputData);

        assertEquals("Carmen",
                userDataAccess.getUser("Sheep").getName());
    }
}
