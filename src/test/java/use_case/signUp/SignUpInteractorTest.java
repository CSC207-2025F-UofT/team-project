package use_case.signUp;

import data_access.UserDataAccess;
import data_access.SecurePasswordHasher;
import entity.user.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.sign_up.PasswordHasher;
import use_case.sign_up.SignUpInteractor;
import use_case.sign_up.SignUpOutputBoundary;
import use_case.sign_up.SignUpOutputData;
import use_case.sign_up.SignUpInputData;
import use_case.sign_up.SignUpAccessInterface;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class SignUpInteractorTest {

    @TempDir
    Path tempDir;

    private UserDataAccess userDataAccess;
    private PasswordHasher passwordHasher;
    private TestPresenter presenter;
    private SignUpInteractor signUpInteractor;

    @BeforeEach
    void setup(){
        userDataAccess = new UserDataAccess(tempDir.resolve("users.json").toString());

        passwordHasher = new SecurePasswordHasher();
        presenter = new TestPresenter();
        signUpInteractor = new SignUpInteractor(
                userDataAccess, presenter, passwordHasher, (zip, country) -> true);
    }

    private static class TestPresenter
            implements SignUpOutputBoundary {

        private SignUpOutputData outputData;
        private String error;

        @Override
        public void prepareSuccessView(SignUpOutputData outputData) {
            this.outputData = outputData;
        }

        @Override
        public void prepareFailView(String error) {
            this.error = error;
        }
    }

    @Test
    void testSuccessfulSignup(){
        SignUpInputData inputData = new SignUpInputData(
                "carmenl", "sheep112", "carmen", "M5S1A1", "CA","sheep112"
        );

        signUpInteractor.execute(inputData);

        assertNotNull(presenter.outputData);
        assertNull(presenter.error);
        assertTrue(userDataAccess.existByUserName("carmenl"));

        User user = userDataAccess.getUser("carmenl");

        assertEquals("carmen", user.getName());
        assertNotEquals("sheep112", user.getPasswordH());
        assertTrue(passwordHasher.verify("sheep112", user.getPasswordH()));
    }

    @Test
    void testMismatchedPasswords(){
        SignUpInputData inputData = new SignUpInputData(
                "carmenl", "sheep112", "carmen", "M5S1A1", "CA","sheep123"
        );

        signUpInteractor.execute(inputData);
        assertEquals("Password does not match.", presenter.error);
        assertNull(presenter.outputData);
        assertFalse(userDataAccess.existByUserName("carmenl"));

    }

    @Test
    void testDuplicateUsername() {
        SignUpInputData inputData = new SignUpInputData(
                "carmenl", "sheep112", "carmen",
                "M5S1A1", "CA", "sheep112"
        );

        signUpInteractor.execute(inputData);

        assertNotNull(presenter.outputData);

        String originalId = userDataAccess.getUser("carmenl").getId();

        presenter.outputData = null;

        signUpInteractor.execute(inputData);

        assertEquals("The username is already taken.", presenter.error);
        assertNull(presenter.outputData);
        assertEquals(originalId,
                userDataAccess.getUser("carmenl").getId());
    }

    @Test
    void testInvalidLocation() {
        signUpInteractor = new SignUpInteractor(
                userDataAccess,
                presenter,
                passwordHasher,
                (zip, country) -> false
        );

        SignUpInputData inputData = new SignUpInputData(
                "carmenl", "sheep112", "carmenl",
                "INVALID", "CA", "sheep112"
        );

        signUpInteractor.execute(inputData);

        assertNotNull(presenter.error);
        assertNull(presenter.outputData);
        assertFalse(userDataAccess.existByUserName("carmenl"));
    }

    @Test
    void testMissingUsername() {
        SignUpInputData inputData = new SignUpInputData(
                "", "sheep123", "carmen",
                "M5S1A1", "CA", "sheep123"
        );

        signUpInteractor.execute(inputData);

        assertEquals("Username is required.", presenter.error);
        assertNull(presenter.outputData);
    }

    @Test
    void testInvalidPasswordLength() {
        SignUpInputData inputData = new SignUpInputData(
                "carmenl", "sheep", "carmen",
                "M5S1A1", "CA", "sheep"
        );

        signUpInteractor.execute(inputData);

        assertNotNull(presenter.error);
        assertNull(presenter.outputData);
        assertFalse(userDataAccess.existByUserName("carmenl"));
    }

    @Test
    void testAccountPersistence() {
        SignUpInputData inputData = new SignUpInputData(
                "carmenl", "sheep112", "carmen",
                "M5S1A1", "CA", "sheep112"
        );

        signUpInteractor.execute(inputData);

        assertNotNull(presenter.outputData);
        assertNull(presenter.error);

        User originalUser = userDataAccess.getUser("carmenl");

        UserDataAccess reopenedDatabase = new UserDataAccess(
                tempDir.resolve("users.json").toString()
        );

        assertTrue(reopenedDatabase.existByUserName("carmenl"));

        User savedUser = reopenedDatabase.getUser("carmenl");

        assertNotNull(savedUser);
        assertEquals(originalUser.getId(), savedUser.getId());
        assertEquals("carmenl", savedUser.getUsername());
        assertEquals("carmen", savedUser.getName());
        assertEquals("M5S1A1", savedUser.getZipCode());
        assertEquals("CA", savedUser.getCountryCode());

        assertEquals(originalUser.getPasswordH(),
                savedUser.getPasswordH());

        assertTrue(passwordHasher.verify(
                "sheep112", savedUser.getPasswordH()));
    }

    @Test
    void testMissingName() {
        SignUpInputData inputData = new SignUpInputData(
                "carmenl", "sheep112", "",
                "M5S1A1", "CA", "sheep112"
        );

        signUpInteractor.execute(inputData);

        assertEquals("Name is required.", presenter.error);
        assertNull(presenter.outputData);
        assertFalse(userDataAccess.existByUserName("carmenl"));
    }

    @Test
    void testMissingZipCode() {
        SignUpInputData inputData = new SignUpInputData(
                "carmenl", "sheep112", "carmen",
                "", "CA", "sheep112"
        );

        signUpInteractor.execute(inputData);

        assertNotNull(presenter.error);
        assertNull(presenter.outputData);
        assertFalse(userDataAccess.existByUserName("carmenl"));
    }

    @Test
    void testZipCodeWithSpaces() {
        SignUpInputData inputData = new SignUpInputData(
                "carmenl", "sheep112", "carmen",
                "M5S 1A1", "CA", "sheep112"
        );

        signUpInteractor.execute(inputData);

        assertNotNull(presenter.error);
        assertNull(presenter.outputData);
        assertFalse(userDataAccess.existByUserName("carmenl"));
    }

    @Test
    void testInvalidCountryCode() {
        SignUpInputData inputData = new SignUpInputData(
                "carmenl", "sheep112", "carmen",
                "M5S1A1", "CAN", "sheep112"
        );

        signUpInteractor.execute(inputData);

        assertNotNull(presenter.error);
        assertNull(presenter.outputData);
        assertFalse(userDataAccess.existByUserName("carmenl"));
    }

    @Test
    void testDatabaseFailure() {
        SignUpAccessInterface failingDatabase =
                new SignUpAccessInterface() {

                    @Override
                    public boolean existByUserName(String username) {
                        return false;
                    }

                    @Override
                    public void save(User user) {
                        throw new IllegalStateException("Unable to save user.");
                    }
                };

        signUpInteractor = new SignUpInteractor(
                failingDatabase,
                presenter,
                passwordHasher,
                (zip, country) -> true
        );

        SignUpInputData inputData = new SignUpInputData(
                "carmenl", "sheep112", "carmen",
                "M5S1A1", "CA", "sheep112"
        );

        assertDoesNotThrow(() -> signUpInteractor.execute(inputData));

        assertNotNull(presenter.error);
        assertNull(presenter.outputData);
    }


}
