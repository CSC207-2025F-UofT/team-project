package use_case.login;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import data_access.InMemoryStudentDataAccessObject;
import entity.Student;
import entity.StudentFactory;
import org.junit.jupiter.api.Test;

class LoginInteractorTest {

  @Test
  void successTest() {
    LoginInputData inputData = new LoginInputData("Paul", "password");
    LoginUserDataAccessInterface userRepository = new InMemoryStudentDataAccessObject();

    // For the success test, we need to add Paul to the data access repository before we log in.
    StudentFactory factory = new StudentFactory();
    Student student = factory.create("Paul", "password");
    userRepository.save(student);

    // This creates a successPresenter that tests whether the test case is as we expect.
    LoginOutputBoundary successPresenter =
        new LoginOutputBoundary() {
          @Override
          public void prepareSuccessView(LoginOutputData user) {
            assertEquals("Paul", user.getUsername());
            assertEquals("Paul", userRepository.getCurrentUsername());
          }

          @Override
          public void prepareFailView(String error) {
            fail("Use case failure is unexpected.");
          }

          @Override
          public void switchToSignUpView() {
            fail("Switching to the signup view is unexpected.");
          }
        };

    LoginInputBoundary interactor = new LoginInteractor(userRepository, successPresenter);
    interactor.execute(inputData);
  }

  @Test
  void failurePasswordMismatchTest() {
    LoginInputData inputData = new LoginInputData("Paul", "wrong");
    LoginUserDataAccessInterface userRepository = new InMemoryStudentDataAccessObject();

    // For this failure test, we need to add Paul to the data access repository before we log in,
    // and
    // the passwords should not match.
    StudentFactory factory = new StudentFactory();
    Student student = factory.create("Paul", "password");
    userRepository.save(student);

    // This creates a presenter that tests whether the test case is as we expect.
    LoginOutputBoundary failurePresenter =
        new LoginOutputBoundary() {
          @Override
          public void prepareSuccessView(LoginOutputData user) {
            // this should never be reached since the test case should fail
            fail("Use case success is unexpected.");
          }

          @Override
          public void prepareFailView(String error) {
            assertEquals("Incorrect password for \"Paul\".", error);
          }

          @Override
          public void switchToSignUpView() {
            fail("Switching to the signup view is unexpected.");
          }
        };

    LoginInputBoundary interactor = new LoginInteractor(userRepository, failurePresenter);
    interactor.execute(inputData);
  }

  @Test
  void failureUserDoesNotExistTest() {
    LoginInputData inputData = new LoginInputData("Paul", "password");
    LoginUserDataAccessInterface userRepository = new InMemoryStudentDataAccessObject();

    // Add Paul to the repo so that when we check later they already exist

    // This creates a presenter that tests whether the test case is as we expect.
    LoginOutputBoundary failurePresenter =
        new LoginOutputBoundary() {
          @Override
          public void prepareSuccessView(LoginOutputData user) {
            // this should never be reached since the test case should fail
            fail("Use case success is unexpected.");
          }

          @Override
          public void prepareFailView(String error) {
            assertEquals("Paul: Account does not exist.", error);
          }

          @Override
          public void switchToSignUpView() {
            fail("Switching to the signup view is unexpected.");
          }
        };

    LoginInputBoundary interactor = new LoginInteractor(userRepository, failurePresenter);
    interactor.execute(inputData);
  }
}
