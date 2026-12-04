package use_case.login;
import data_access.InMemoryUserDataAccessObject;
import entity.UserFactory;
import entity.UserProfile;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LoginInteractorTest {
    // Fake presenter
    private static class OutputRecorder
            implements LoginOutputBoudary {

        LoginOutputData success;
        String failure;

        @Override
        public void prepareSuccessView(LoginOutputData data) {
            success = data;
        }

        @Override
        public void prepareFailureView(String error) {
            failure = error;
        }
    }

    @Test
    void successTest() {
        // Test success

        LoginInputData inputData =
                new LoginInputData("Paul", "password");

        InMemoryUserDataAccessObject userRepository =
                new InMemoryUserDataAccessObject();

        UserFactory factory = new UserFactory();

        UserProfile user =
                factory.create(1, "Paul", "hashed:password");

        userRepository.saveUserProfile(user);

        OutputRecorder recorder = new OutputRecorder();

        LoginInputBoundary interactor =
                new LoginInteractor(userRepository, recorder);

        interactor.execute(inputData);

        assertNotNull(recorder.success);
        assertEquals("Paul", recorder.success.getUserName());
        assertEquals(1, recorder.success.getUserId());
        assertNull(recorder.failure);
    }

    @Test
    void failureWrongPasswordTest() {
        // Test wrong password

        LoginInputData inputData =
                new LoginInputData("Paul", "wrong");

        InMemoryUserDataAccessObject userRepository =
                new InMemoryUserDataAccessObject();

        UserFactory factory = new UserFactory();

        UserProfile user =
                factory.create(1, "Paul", "hashed:password");

        userRepository.saveUserProfile(user);

        OutputRecorder recorder = new OutputRecorder();

        LoginInputBoundary interactor =
                new LoginInteractor(userRepository, recorder);

        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals(
                "Incorrect username or password.",
                recorder.failure);
    }

    @Test
    void failureUserNotFoundTest() {
        //Test wrong username

        LoginInputData inputData =
                new LoginInputData("Paul", "password");

        LoginDataAccessInterface userRepository =
                new InMemoryUserDataAccessObject();

        OutputRecorder recorder = new OutputRecorder();

        LoginInputBoundary interactor =
                new LoginInteractor(userRepository, recorder);

        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals(
                "Incorrect username or password.",
                recorder.failure);
    }

    @Test
    void failureEmptyUsernameTest() {
        // Test empty username.

        LoginInputData inputData =
                new LoginInputData("", "password");

        LoginDataAccessInterface userRepository =
                new InMemoryUserDataAccessObject();

        OutputRecorder recorder = new OutputRecorder();

        LoginInputBoundary interactor =
                new LoginInteractor(userRepository, recorder);

        interactor.execute(inputData);

        assertNull(recorder.success);
        assertEquals(
                "Username and password are required.",
                recorder.failure);
    }

    @Test
    void failureEmptyPasswordTest() {
        // Test empty password.

        LoginInputData inputData =
                new LoginInputData("Paul", "");

        LoginDataAccessInterface userRepository =
                new InMemoryUserDataAccessObject();

        OutputRecorder recorder = new OutputRecorder();

        LoginInputBoundary interactor =
                new LoginInteractor(userRepository, recorder);

        interactor.execute(inputData);

        assertNull(recorder.success);
        assertEquals(
                "Username and password are required.",
                recorder.failure);
    }

    @Test
    void failureNullUsername() {
        // Test null username.
        InMemoryUserDataAccessObject dao =
                new InMemoryUserDataAccessObject();

        OutputRecorder recorder = new OutputRecorder();

        LoginInteractor interactor =
                new LoginInteractor(dao, recorder);

        LoginInputData inputData =
                new LoginInputData(null, "password123");

        interactor.execute(inputData);

        assertEquals("Username and password are required.",
                recorder.failure);
    }

    @Test
    void failureNullPassword() {
        // Test null password.
        InMemoryUserDataAccessObject dao =
                new InMemoryUserDataAccessObject();

        OutputRecorder recorder = new OutputRecorder();

        LoginInteractor interactor =
                new LoginInteractor(dao, recorder);

        LoginInputData inputData =
                new LoginInputData("Alice", null);

        interactor.execute(inputData);

        assertEquals("Username and password are required.",
                recorder.failure);
    }

    @Test
    void failureDataAccessException() {
        // Test data access exception.
        InMemoryUserDataAccessObject dao =
                new InMemoryUserDataAccessObject() {
                    @Override
                    public UserProfile findUserByUsername(
                            String username) {
                        throw new IllegalStateException();
                    }
                };

        OutputRecorder recorder = new OutputRecorder();

        LoginInteractor interactor =
                new LoginInteractor(dao, recorder);

        LoginInputData inputData =
                new LoginInputData("Alice", "password123");

        interactor.execute(inputData);

        assertEquals("Unable to log in.",
                recorder.failure);
    }
}
