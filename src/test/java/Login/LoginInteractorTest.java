package Login;

import entities.User;
import org.junit.jupiter.api.Test;
import use_case.Login.LoginInputBoundary;
import use_case.Login.LoginInputData;
import use_case.Login.LoginInteractor;
import use_case.Login.LoginOutputBoundary;
import use_case.Login.LoginOutputData;
import use_case.Login.LoginUserDataAccessInterface;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Unit tests for LoginInteractor.
 */
final class LoginInteractorTest {

  /**
   * Dedicated in-memory mock DAO implementing LoginUserDataAccessInterface,
   * avoiding external file or network dependencies so tests run reliably
   * and remain fully deterministic.
   */
  private static final class InMemoryLoginUserDataAccessObject
      implements LoginUserDataAccessInterface {

    /** Map storing mock users keyed by username. */
    private final Map<String, User> users = new HashMap<>();

    /** Tracks the currently logged-in username. */
    private String currentUsername;

    /**
     * Saves a user into the in-memory repository.
     *
     * @param user the user to save
     */
    public void save(final User user) {
      users.put(user.getName(), user);
    }

    /**
     * Returns the username of the currently logged-in user.
     *
     * @return the current username, or null if none is logged in
     */
    public String getCurrentUsername() {
      return currentUsername;
    }

    @Override
    public boolean existByName(final String username) {
      return users.containsKey(username);
    }

    @Override
    public boolean checkPassword(final String username,
                                 final String password) {
      User user = users.get(username);
      return user != null && user.getPassword().equals(password);
    }

    @Override
    public User get(final String username) {
      return users.get(username);
    }

    @Override
    public void setCurrentUsername(final String username) {
      this.currentUsername = username;
    }
  }

  /**
   * Tests successful login with valid username and password.
   */
  @Test
  void successTest() {
    LoginInputData inputData = new LoginInputData("Paul", "password");
    InMemoryLoginUserDataAccessObject userRepository =
        new InMemoryLoginUserDataAccessObject();

    // Pre-populate a valid user
    User user = new User("Paul", "password");
    userRepository.save(user);

    LoginOutputBoundary successPresenter = new LoginOutputBoundary() {
      @Override
      public void prepareSuccessView(final LoginOutputData outputData) {
        assertEquals("Paul", outputData.getUsername());
        assertEquals("Paul", userRepository.getCurrentUsername());
      }

      @Override
      public void prepareFailView(final String error) {
        fail("Use case failure is unexpected.");
      }
    };

    LoginInputBoundary interactor =
        new LoginInteractor(userRepository, successPresenter);
    interactor.execute(inputData);
  }

  /**
   * Tests login failure when the provided password does not match.
   */
  @Test
  void failurePasswordMismatchTest() {
    LoginInputData inputData = new LoginInputData("Paul", "wrong");
    InMemoryLoginUserDataAccessObject userRepository =
        new InMemoryLoginUserDataAccessObject();

    User user = new User("Paul", "password");
    userRepository.save(user);

    LoginOutputBoundary failurePresenter = new LoginOutputBoundary() {
      @Override
      public void prepareSuccessView(final LoginOutputData outputData) {
        fail("Use case success is unexpected.");
      }

      @Override
      public void prepareFailView(final String error) {
        assertEquals("Incorrect password. Try again!", error);
        assertNull(userRepository.getCurrentUsername());
      }
    };

    LoginInputBoundary interactor =
        new LoginInteractor(userRepository, failurePresenter);
    interactor.execute(inputData);
  }

  /**
   * Tests login failure when the requested user account does not exist.
   */
  @Test
  void failureUserDoesNotExistTest() {
    LoginInputData inputData = new LoginInputData("Paul", "password");
    InMemoryLoginUserDataAccessObject userRepository =
        new InMemoryLoginUserDataAccessObject();

    // Do not save any user to directly test the non-existent user branch
    LoginOutputBoundary failurePresenter = new LoginOutputBoundary() {
      @Override
      public void prepareSuccessView(final LoginOutputData outputData) {
        fail("Use case success is unexpected.");
      }

      @Override
      public void prepareFailView(final String error) {
        assertEquals("PaulAccount doesn't exist", error);
        assertNull(userRepository.getCurrentUsername());
      }
    };

    LoginInputBoundary interactor =
        new LoginInteractor(userRepository, failurePresenter);
    interactor.execute(inputData);
  }
}
