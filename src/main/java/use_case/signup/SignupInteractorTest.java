package use_case.signup;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import entity.User;
import use_case.authentication.PasswordHasher;

/**
 * Standalone tests for registration validation and account creation.
 */
public class SignupInteractorTest {
    private static int checks;

    public static void main(String[] args) {
        testSuccessfulRegistration();
        testInvalidRequests();
        testDuplicateEmail();
        testStorageFailure();

        System.out.println("PASS: " + checks + " signup checks");
    }

    private static void testSuccessfulRegistration() {
        TestUsers users = new TestUsers();
        TestPresenter presenter = new TestPresenter();
        SignupInteractor interactor = createInteractor(users, presenter);

        interactor.execute(new SignupInputData(
                " Elya ", " ELYA@example.com ",
                "TestPassword123", "TestPassword123"));

        User saved = users.findByEmail("elya@example.com");
        check(saved != null, "Account is saved");
        check("Elya".equals(saved.getDisplayName()), "Name is trimmed");
        check("elya@example.com".equals(saved.getEmail()),
                "Email is normalized");
        check(!saved.getUserId().isBlank(), "User ID is generated");
        check("test-hash:TestPassword123".equals(saved.getPasswordHash()),
                "Password hasher is used");
        check(!"TestPassword123".equals(saved.getPasswordHash()),
                "Plain password is not stored");
        check(presenter.success != null && presenter.error == null,
                "Success is presented");
        check("elya@example.com".equals(presenter.success.getEmail()),
                "Success contains the registered email");
    }

    private static void testInvalidRequests() {
        SignupInputData[] invalidRequests = {
                null,
                new SignupInputData("", "a@example.com", "abc", "abc"),
                new SignupInputData("Elya", "", "abc", "abc"),
                new SignupInputData("Elya", "a@example.com", "", ""),
                new SignupInputData("Elya", "a@example.com", "abc", ""),
                new SignupInputData(null, "a@example.com", "abc", "abc"),
                new SignupInputData("Elya", null, "abc", "abc"),
                new SignupInputData("Elya", "a@example.com", null, "abc"),
                new SignupInputData("Elya", "a@example.com", "abc", null),
                new SignupInputData("Elya", "invalid", "abc", "abc"),
                new SignupInputData("Elya", "a@example.com", "abc", "different")
        };

        for (int index = 0; index < invalidRequests.length; index++) {
            TestUsers users = new TestUsers();
            TestPresenter presenter = new TestPresenter();

            createInteractor(users, presenter).execute(invalidRequests[index]);

            check(presenter.error != null && !presenter.error.isBlank(),
                    "Invalid request reports an error: " + index);
            check(presenter.success == null && users.accounts.isEmpty(),
                    "Invalid request creates no account: " + index);
        }
    }

    private static void testDuplicateEmail() {
        TestUsers users = new TestUsers();
        users.save(new User(
                "existing-id", "Existing", "elya@example.com", "existing-hash"));
        TestPresenter presenter = new TestPresenter();

        createInteractor(users, presenter).execute(new SignupInputData(
                "Another User", " ELYA@example.com ", "abc", "abc"));

        check(presenter.error != null && presenter.success == null,
                "Duplicate email is rejected");
        check(users.accounts.size() == 1, "No duplicate account is saved");
        check("existing-hash".equals(
                        users.findByEmail("elya@example.com").getPasswordHash()),
                "Existing account is unchanged");
    }

    private static void testStorageFailure() {
        TestUsers users = new TestUsers();
        users.failOnSave = true;
        TestPresenter presenter = new TestPresenter();

        createInteractor(users, presenter).execute(new SignupInputData(
                "Elya", "elya@example.com", "abc", "abc"));

        check(presenter.error != null && presenter.success == null,
                "Storage failure is presented");
        check(users.accounts.isEmpty(), "Failed save creates no account");
    }

    private static SignupInteractor createInteractor(
            TestUsers users, TestPresenter presenter) {
        return new SignupInteractor(users, new TestHasher(), presenter);
    }

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    /**
     * In-memory storage used only by these tests.
     */
    private static class TestUsers implements SignupUserDataAccessInterface {
        private final Map<String, User> accounts = new HashMap<>();
        private boolean failOnSave;

        @Override
        public User findByEmail(String email) {
            return accounts.get(email.trim().toLowerCase(Locale.ROOT));
        }

        @Override
        public void save(User user) {
            if (failOnSave) {
                throw new UncheckedIOException(
                        new IOException("Simulated storage failure"));
            }
            accounts.put(
                    user.getEmail().trim().toLowerCase(Locale.ROOT), user);
        }
    }

    /**
     * Predictable test double; not a real password hashing algorithm.
     */
    private static class TestHasher implements PasswordHasher {
        @Override
        public String hash(String password) {
            return "test-hash:" + password;
        }

        @Override
        public boolean matches(String password, String storedHash) {
            return hash(password).equals(storedHash);
        }
    }

    private static class TestPresenter implements SignupOutputBoundary {
        private SignupOutputData success;
        private String error;

        @Override
        public void prepareSuccessView(SignupOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}