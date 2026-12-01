package use_case.signup;

import static org.junit.jupiter.api.Assertions.*;

import data_access.InMemoryUserDataAccessObject;
import entity.User;
import entity.UserFactory;
import org.junit.jupiter.api.Test;

class SignupInteractorTest {

  @Test
  void successTest() {
    SignupInputData inputData = new SignupInputData("Paul", "password", "password");
    SignupUserDataAccessInterface userRepository = new InMemoryUserDataAccessObject();

    // This creates a successPresenter that tests whether the test case is as we expect.
    SignupOutputBoundary successPresenter =
        new SignupOutputBoundary() {
          @Override
          public void prepareSuccessView(SignupOutputData user) {
            // 2 things to check: the output data is correct, and the user has been created in the
            // DAO.
            assertEquals("Paul", user.getUsername());
            assertTrue(userRepository.existsByName("Paul"));
          }

          @Override
          public void prepareFailView(String error) {
            fail("Use case failure is unexpected.");
          }

          @Override
          public void switchToLoginView() {
            // This is expected
          }
        };

    SignupInputBoundary interactor =
        new SignupInteractor(userRepository, successPresenter, new UserFactory());
    interactor.execute(inputData);
  }

  @Test
  void failurePasswordMismatchTest() {
    SignupInputData inputData = new SignupInputData("Paul", "password", "wrong");
    SignupUserDataAccessInterface userRepository = new InMemoryUserDataAccessObject();

    // This creates a presenter that tests whether the test case is as we expect.
    SignupOutputBoundary failurePresenter =
        new SignupOutputBoundary() {
          @Override
          public void prepareSuccessView(SignupOutputData user) {
            // this should never be reached since the test case should fail
            fail("Use case success is unexpected.");
          }

          @Override
          public void prepareFailView(String error) {
            assertEquals("Passwords don't match.", error);
          }

          @Override
          public void switchToLoginView() {
            // This is expected
          }
        };

    SignupInputBoundary interactor =
        new SignupInteractor(userRepository, failurePresenter, new UserFactory());
    interactor.execute(inputData);
  }

  @Test
  void failureUserExistsTest() {
    SignupInputData inputData = new SignupInputData("Paul", "password", "wrong");
    SignupUserDataAccessInterface userRepository = new InMemoryUserDataAccessObject();

    // Add Paul to the repo so that when we check later they already exist
    UserFactory factory = new UserFactory();
    User user = factory.create("Paul", "pwd");
    userRepository.save(user);

    // This creates a presenter that tests whether the test case is as we expect.
    SignupOutputBoundary failurePresenter =
        new SignupOutputBoundary() {
          @Override
          public void prepareSuccessView(SignupOutputData user) {
            // this should never be reached since the test case should fail
            fail("Use case success is unexpected.");
          }

          @Override
          public void prepareFailView(String error) {
            assertEquals("User already exists.", error);
          }

          @Override
          public void switchToLoginView() {
            // This is expected
          }
        };

    SignupInputBoundary interactor =
        new SignupInteractor(userRepository, failurePresenter, new UserFactory());
    interactor.execute(inputData);
  }

  @Test
  void failureEmptyPasswordTest() {
    SignupInputData inputData = new SignupInputData("Paul", "", "");
    assertFailsWith(inputData, "New password cannot be empty");
  }

  @Test
  void failureEmptyUsernameTest() {
    SignupInputData inputData = new SignupInputData("", "password", "password");
    assertFailsWith(inputData, "Username cannot be empty");
  }

  /**
   * Runs signup with the given input and checks that it fails with the expected message and saves
   * no user.
   */
  private static void assertFailsWith(SignupInputData inputData, String expectedError) {
    SignupUserDataAccessInterface userRepository = new InMemoryUserDataAccessObject();
    String[] error = new String[1];

    SignupOutputBoundary failurePresenter =
        new SignupOutputBoundary() {
          @Override
          public void prepareSuccessView(SignupOutputData user) {
            fail("Use case success is unexpected.");
          }

          @Override
          public void prepareFailView(String message) {
            error[0] = message;
          }

          @Override
          public void switchToLoginView() {
            fail("Switching views is unexpected.");
          }
        };

    new SignupInteractor(userRepository, failurePresenter, new UserFactory()).execute(inputData);

    assertEquals(expectedError, error[0]);
    assertFalse(userRepository.existsByName(inputData.getUsername()));
  }
}
