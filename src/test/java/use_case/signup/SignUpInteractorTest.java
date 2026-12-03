package use_case.signup;
import data_access.InMemoryUserDataAccessObject;

import entity.UserFactory;
import entity.UserProfile;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SignUpInteractorTest {
    // Fake presenter
    private static class OutputRecorder
            implements SignUpOutputBoundary {

        SignUpOutputData success;
        String failure;

        @Override
        public void prepareSuccessView(SignUpOutputData data) {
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
        SignUpInputData inputData =
                new SignUpInputData(
                        "Paul", "password", "password");

        SignUpDataAccessInterface userRepository =
                new InMemoryUserDataAccessObject();

        OutputRecorder recorder = new OutputRecorder();

        SignUpInputBoundary interactor =
                new SignUpInteractor(
                        userRepository,
                        recorder,
                        password -> "hashed:" + password,
                        new UserFactory());

        interactor.execute(inputData);

        assertNotNull(recorder.success);
        assertEquals("Paul", recorder.success.getUserName());
        assertNull(recorder.failure);

        assertTrue(userRepository.existUserName("Paul"));
    }

    @Test
    void failurePasswordMismatchTest() {
        // Test unmatched password.

        SignUpInputData inputData =
                new SignUpInputData(
                        "Paul", "password", "wrong");

        SignUpDataAccessInterface userRepository =
                new InMemoryUserDataAccessObject();

        OutputRecorder recorder = new OutputRecorder();

        SignUpInputBoundary interactor =
                new SignUpInteractor(
                        userRepository,
                        recorder,
                        password -> "hashed:" + password,
                        new UserFactory());

        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("Passwords are not same", recorder.failure);

        assertFalse(userRepository.existUserName("Paul"));
    }

    @Test
    void failureUserExistsTest() {
        // Test existed username

        SignUpInputData inputData =
                new SignUpInputData(
                        "Paul", "password", "password");

        SignUpDataAccessInterface userRepository =
                new InMemoryUserDataAccessObject();

        UserFactory factory = new UserFactory();

        UserProfile user =
                factory.create(1, "Paul", "hashed:pwd");

        userRepository.saveUserProfile(user);

        OutputRecorder recorder = new OutputRecorder();

        SignUpInputBoundary interactor =
                new SignUpInteractor(
                        userRepository,
                        recorder,
                        password -> "hashed:" + password,
                        factory);

        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("Name already exists", recorder.failure);

        assertTrue(userRepository.existUserName("Paul"));
    }

    @Test
    void failureEmptyUsernameTest() {
        // Test empty username.
        SignUpInputData inputData =
                new SignUpInputData(
                        "", "password", "password");

        SignUpDataAccessInterface userRepository =
                new InMemoryUserDataAccessObject();

        OutputRecorder recorder = new OutputRecorder();

        SignUpInputBoundary interactor =
                new SignUpInteractor(
                        userRepository,
                        recorder,
                        password -> "hashed:" + password,
                        new UserFactory());

        interactor.execute(inputData);

        assertNull(recorder.success);
        assertEquals("Username is required.", recorder.failure);

        assertFalse(userRepository.existUserName(""));
    }

    @Test
    void failureEmptyPasswordTest() {
        // Test empty password.
        SignUpInputData inputData =
                new SignUpInputData("Paul", "", "");

        SignUpDataAccessInterface userRepository =
                new InMemoryUserDataAccessObject();

        OutputRecorder recorder = new OutputRecorder();

        SignUpInputBoundary interactor =
                new SignUpInteractor(
                        userRepository,
                        recorder,
                        password -> "hashed:" + password,
                        new UserFactory());

        interactor.execute(inputData);

        assertNull(recorder.success);
        assertEquals("Password is required.", recorder.failure);

        assertFalse(userRepository.existUserName("Paul"));
    }

    @Test
    void failureNullUsernameTest() {
        // Test null username.

        SignUpInputData inputData =
                new SignUpInputData(
                        null, "password", "password");

        SignUpDataAccessInterface userRepository =
                new InMemoryUserDataAccessObject();

        OutputRecorder recorder = new OutputRecorder();

        SignUpInputBoundary interactor =
                new SignUpInteractor(
                        userRepository,
                        recorder,
                        password -> "hashed:" + password,
                        new UserFactory());

        interactor.execute(inputData);

        assertNull(recorder.success);
        assertEquals("Username is required.", recorder.failure);
    }

    @Test
    void failureNullPasswordTest() {
        // Test null password.

        SignUpInputData inputData =
                new SignUpInputData("Paul", null, null);

        SignUpDataAccessInterface userRepository =
                new InMemoryUserDataAccessObject();

        OutputRecorder recorder = new OutputRecorder();

        SignUpInputBoundary interactor =
                new SignUpInteractor(
                        userRepository,
                        recorder,
                        password -> "hashed:" + password,
                        new UserFactory());

        interactor.execute(inputData);

        assertNull(recorder.success);
        assertEquals("Password is required.", recorder.failure);

        assertFalse(userRepository.existUserName("Paul"));
    }

    @Test
    void failureDataAccessExceptionTest() {
        // Test data access exception.

        SignUpInputData inputData =
                new SignUpInputData(
                        "Paul", "password", "password");

        SignUpDataAccessInterface userRepository =
                new InMemoryUserDataAccessObject() {
                    @Override
                    public void saveUserProfile(UserProfile user) {
                        throw new IllegalStateException();
                    }
                };

        OutputRecorder recorder = new OutputRecorder();

        SignUpInputBoundary interactor =
                new SignUpInteractor(
                        userRepository,
                        recorder,
                        password -> "hashed:" + password,
                        new UserFactory());

        interactor.execute(inputData);

        assertNull(recorder.success);
        assertEquals(
                "Unable to register account. Please try again.",
                recorder.failure);

        assertFalse(userRepository.existUserName("Paul"));
    }
}
