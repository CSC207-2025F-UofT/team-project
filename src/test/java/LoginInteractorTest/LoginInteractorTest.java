package LoginInteractorTest;

import entities.User;
import org.junit.jupiter.api.Test;
import use_case.Login.LoginInputData;
import use_case.Login.LoginInputBoundary;
import use_case.Login.LoginInteractor;
import use_case.Login.LoginOutputBoundary;
import use_case.Login.LoginOutputData;
import use_case.Login.LoginUserDataAccessInterface;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.fail;

class LoginInteractorTest {

    @Test
    void successTest() {
        LoginInputData inputData = new LoginInputData("Paul", "password");
        InMemoryLoginUserDataAccess userRepo =
                new InMemoryLoginUserDataAccess();
        userRepo.save(new User("Paul", "password"));

        LoginOutputBoundary successPresenter = new LoginOutputBoundary() {
            @Override
            public void prepareSuccessView(LoginOutputData user) {
                assertEquals("Paul", user.getUsername());
                assertEquals("Paul", userRepo.getCurrentUsername());
            }

            @Override
            public void prepareFailView(String error) {
                fail("Use case failure is unexpected.");
            }
        };

        LoginInputBoundary interactor =
                new LoginInteractor(userRepo, successPresenter);
        interactor.execute(inputData);
    }

    @Test
    void failurePasswordMismatchTest() {
        LoginInputData inputData = new LoginInputData("Paul", "wrong");
        InMemoryLoginUserDataAccess userRepo =
                new InMemoryLoginUserDataAccess();
        userRepo.save(new User("Paul", "password"));

        LoginOutputBoundary failurePresenter = new LoginOutputBoundary() {
            @Override
            public void prepareSuccessView(LoginOutputData user) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("Incorrect password. Try again!", error);
                assertNull(userRepo.getCurrentUsername());
            }
        };

        LoginInputBoundary interactor =
                new LoginInteractor(userRepo, failurePresenter);
        interactor.execute(inputData);
    }

    @Test
    void failureUserDoesNotExistTest() {
        LoginInputData inputData = new LoginInputData("Paul", "password");
        InMemoryLoginUserDataAccess userRepo =
                new InMemoryLoginUserDataAccess();

        LoginOutputBoundary failurePresenter = new LoginOutputBoundary() {
            @Override
            public void prepareSuccessView(LoginOutputData user) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("PaulAccount doesn't exist", error);
                assertNull(userRepo.getCurrentUsername());
            }
        };

        LoginInputBoundary interactor =
                new LoginInteractor(userRepo, failurePresenter);
        interactor.execute(inputData);
    }

    private static class InMemoryLoginUserDataAccess
            implements LoginUserDataAccessInterface {

        private final Map<String, User> users = new HashMap<>();
        private String currentUsername;

        @Override
        public boolean existByName(String username) {
            return users.containsKey(username);
        }

        @Override
        public void save(User user) {
            users.put(user.getName(), user);
        }

        @Override
        public User get(String username) {
            return users.get(username);
        }

        @Override
        public boolean checkPassword(String username, String password) {
            User user = users.get(username);
            return user != null && user.getPassword().equals(password);
        }

        @Override
        public void setCurrentUsername(String name) {
            this.currentUsername = name;
        }

        @Override
        public String getCurrentUsername() {
            return currentUsername;
        }
    }
}