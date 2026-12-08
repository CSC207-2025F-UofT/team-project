package use_case.signup;

import data_access.FileUserDataAccessObject;
import entity.User;
import entity.UserFactory;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import support.AccountTestData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SignupInteractorTest {
    private final AccountTestData.Users users = new AccountTestData.Users();
    private String error;
    private String created;
    private boolean switched;
    private final SignupOutputBoundary output = new SignupOutputBoundary() {
        public void prepareSuccessView(SignupOutputData data) {
            created = data.getUsername();
        }

        public void prepareFailView(String message) {
            error = message;
        }

        public void switchToLoginView() {
            switched = true;
        }
    };
    private final SignupInteractor interactor =
            new SignupInteractor(users, output, new UserFactory(), AccountTestData.PASSWORDS);

    @Test
    void createsAnAccountWithAnEncodedPassword() {
        interactor.execute(new SignupInputData(" William ", "example-pass", "example-pass"));
        assertEquals("William", created);
        assertEquals("test:example-pass", users.get("William").getPasswordHash());
        assertNull(users.getCurrentUsername(), "Signup must not silently log the user in.");
        assertNull(error);
    }

    @Test
    void duplicateNameDoesNotReplaceAnExistingAccount() {
        interactor.execute(new SignupInputData("William", "original-pass", "original-pass"));
        created = null;
        interactor.execute(new SignupInputData("William", "different-pass", "different-pass"));
        assertNotNull(error);
        assertNull(created);
        assertEquals("test:original-pass", users.get("William").getPasswordHash());
    }

    @Test
    void anotherApplicationTakingTheNameDuringSignupShowsTheUsualDuplicateMessage(@TempDir Path directory) {
        Path file = directory.resolve("accounts.properties");
        FileUserDataAccessObject first = new FileUserDataAccessObject(file);
        FileUserDataAccessObject second = new FileUserDataAccessObject(file);
        // A second application finishes signup after the first checked availability.
        UserFactory registerInSecondApp = new UserFactory() {
            @Override
            public User create(String name, String passwordHash) {
                second.save(new User(name, "original-hash"));
                return super.create(name, passwordHash);
            }
        };
        SignupInteractor firstSignup =
                new SignupInteractor(first, output, registerInSecondApp, AccountTestData.PASSWORDS);
        firstSignup.execute(new SignupInputData("Alice", "new-password", "new-password"));
        assertEquals("That username is already taken.", error);
        assertNull(created);
        assertEquals("original-hash", first.get("Alice").getPasswordHash());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "name with spaces", "a/b", "abcdefghijklmnopqrstuvwxyz1234567"})
    void rejectsInvalidNames(String name) {
        interactor.execute(new SignupInputData(name, "example-pass", "example-pass"));
        assertNotNull(error);
        assertTrue(users.records.isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"short"})
    void rejectsInvalidPasswords(String password) {
        interactor.execute(new SignupInputData("William", password, password));
        assertNotNull(error);
        assertTrue(users.records.isEmpty());
    }

    @Test
    void rejectsOversizedPassword() {
        String password = "a".repeat(129);
        interactor.execute(new SignupInputData("William", password, password));
        assertNotNull(error);
        assertTrue(users.records.isEmpty());
    }

    @Test
    void rejectsMismatchedPasswords() {
        interactor.execute(new SignupInputData("William", "example-pass", "different-pass"));
        assertNotNull(error);
        assertTrue(users.records.isEmpty());
    }

    @Test
    void reportsStorageFailureWithoutReportingSuccess() {
        users.failSave = true;
        interactor.execute(new SignupInputData("William", "example-pass", "example-pass"));
        assertNotNull(error);
        assertNull(created);
    }

    @Test
    void supportsReturningToLogin() {
        interactor.switchToLoginView();
        assertTrue(switched);
    }
}
