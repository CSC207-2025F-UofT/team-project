package use_case.signup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import data_access.InMemoryUserDataAccessObject;
import entity.User;
import entity.UserFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SignupInteractorTest {

    private InMemoryUserDataAccessObject userRepository;
    private UserFactory userFactory;

    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserDataAccessObject();
        userFactory = new UserFactory();
    }

    @Test
    void successTest() {
        SignupInputData inputData = new SignupInputData("Paul", "password", "password");
        final boolean[] successCalled = {false};

        SignupOutputBoundary presenter = new FailOnErrorPresenter() {
            @Override
            public void prepareSuccessView(SignupOutputData outputData) {
                assertEquals("Paul", outputData.getUsername());
                assertTrue(userRepository.existsByName("Paul"));
                assertEquals("password", userRepository.get("Paul").getPassword());
                successCalled[0] = true;
            }
        };

        new SignupInteractor(userRepository, presenter, userFactory).execute(inputData);
        assertTrue(successCalled[0], "prepareSuccessView was not called.");
    }

    @Test
    void failurePasswordMismatchTest() {
        SignupInputData inputData = new SignupInputData("Paul", "password", "wrong");
        runFailureTest(inputData, "Passwords don't match.");
        assertFalse(userRepository.existsByName("Paul"));
    }

    @Test
    void failureUserExistsTest() {
        userRepository.save(new User("Paul", "pwd"));
        SignupInputData inputData = new SignupInputData("Paul", "password", "password");
        runFailureTest(inputData, "User already exists.");
        // The existing user must not be overwritten.
        assertEquals("pwd", userRepository.get("Paul").getPassword());
    }

    @Test
    void failureEmptyPasswordTest() {
        SignupInputData inputData = new SignupInputData("Paul", "", "");
        runFailureTest(inputData, "New password cannot be empty");
        assertFalse(userRepository.existsByName("Paul"));
    }

    @Test
    void failureEmptyUsernameTest() {
        SignupInputData inputData = new SignupInputData("", "password", "password");
        runFailureTest(inputData, "Username cannot be empty");
        assertFalse(userRepository.existsByName(""));
    }

    @Test
    void switchToLoginViewTest() {
        final boolean[] switched = {false};
        SignupOutputBoundary presenter = new FailOnErrorPresenter() {
            @Override
            public void switchToLoginView() {
                switched[0] = true;
            }
        };

        new SignupInteractor(userRepository, presenter, userFactory).switchToLoginView();
        assertTrue(switched[0]);
    }

    /**
     * Runs the interactor and checks that it fails with the expected message.
     */
    private void runFailureTest(SignupInputData inputData, String expectedError) {
        final boolean[] failCalled = {false};
        SignupOutputBoundary presenter = new FailOnErrorPresenter() {
            @Override
            public void prepareSuccessView(SignupOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                assertEquals(expectedError, errorMessage);
                failCalled[0] = true;
            }
        };

        new SignupInteractor(userRepository, presenter, userFactory).execute(inputData);
        assertTrue(failCalled[0], "prepareFailView was not called.");
    }

    /**
     * A presenter that fails the test on any call that a test does not override.
     */
    private static class FailOnErrorPresenter implements SignupOutputBoundary {
        @Override
        public void prepareSuccessView(SignupOutputData outputData) {
            fail("prepareSuccessView is unexpected.");
        }

        @Override
        public void prepareFailView(String errorMessage) {
            fail("Use case failure is unexpected: " + errorMessage);
        }

        @Override
        public void switchToLoginView() {
            fail("switchToLoginView is unexpected.");
        }
    }
}
