package use_case.login;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import data_access.InMemoryUserDataAccessObject;
import entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LoginInteractorTest {

    private InMemoryUserDataAccessObject userRepository;

    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserDataAccessObject();
        userRepository.save(new User("Paul", "password"));
    }

    @Test
    void successTest() {
        LoginInputData inputData = new LoginInputData("Paul", "password");
        final boolean[] successCalled = {false};

        LoginOutputBoundary presenter = new LoginOutputBoundary() {
            @Override
            public void prepareSuccessView(LoginOutputData outputData) {
                assertEquals("Paul", outputData.getUsername());
                successCalled[0] = true;
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Use case failure is unexpected: " + errorMessage);
            }
        };

        new LoginInteractor(userRepository, presenter).execute(inputData);
        assertTrue(successCalled[0], "prepareSuccessView was not called.");
        assertEquals("Paul", userRepository.getCurrentUsername());
    }

    @Test
    void failureIncorrectPasswordTest() {
        LoginInputData inputData = new LoginInputData("Paul", "wrong");
        runFailureTest(inputData, LoginInteractor.LOGIN_FAILED_MESSAGE);
    }

    @Test
    void failureUserDoesNotExistTest() {
        LoginInputData inputData = new LoginInputData("Alice", "password");
        runFailureTest(inputData, LoginInteractor.LOGIN_FAILED_MESSAGE);
    }

    /**
     * Runs the interactor, checks that it fails with the expected message,
     * and checks that no one is logged in afterwards.
     */
    private void runFailureTest(LoginInputData inputData, String expectedError) {
        final boolean[] failCalled = {false};

        LoginOutputBoundary presenter = new LoginOutputBoundary() {
            @Override
            public void prepareSuccessView(LoginOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                assertEquals(expectedError, errorMessage);
                failCalled[0] = true;
            }
        };

        new LoginInteractor(userRepository, presenter).execute(inputData);
        assertTrue(failCalled[0], "prepareFailView was not called.");
        assertNull(userRepository.getCurrentUsername());
    }
}
