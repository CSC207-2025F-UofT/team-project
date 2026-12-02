package use_case.login;

import data_access.SQLiteDataAccessObject;
import entity.User;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LoginInteractorTest {

    @Test
    void successTest() {
        LoginInputData inputData = new LoginInputData("Test", "testpassword");
        LoginDataAccessInterface dataAccessObject = new SQLiteDataAccessObject();

        User testUser = new User("Test", "testpassword");
        dataAccessObject.save(testUser);

        LoginOutputBoundary successPresenter = new LoginOutputBoundary() {
            @Override
            public void prepareSuccessView(LoginOutputData loginOutputData) {
                assertEquals("Test", testUser.getUsername());
                assertEquals("Test", dataAccessObject.get("Test").getUsername());
                assertEquals("testpassword", dataAccessObject.get("Test").getPassword());
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Use case failure is unexpected.");
            }
        };

        LoginInteractor interactor = new LoginInteractor(successPresenter, dataAccessObject);
        interactor.execute(inputData);

        dataAccessObject.remove(testUser.getUsername());

    }

    @Test
    void usernameNotExistsTest() {
        LoginInputData inputData = new LoginInputData("Test1", "testpassword");
        LoginDataAccessInterface dataAccessObject = new SQLiteDataAccessObject();

        User testUser = new User("Test", "testpassword");
        dataAccessObject.save(testUser);

        LoginOutputBoundary failurePresenter = new LoginOutputBoundary() {
            @Override
            public void prepareSuccessView(LoginOutputData loginOutputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                assertEquals("Account with that username does not exist.", errorMessage);
            }
        };

        LoginInteractor interactor = new LoginInteractor(failurePresenter, dataAccessObject);
        interactor.execute(inputData);

        dataAccessObject.remove(testUser.getUsername());

    }

    @Test
    void incorrectPasswordTest() {
        LoginInputData inputData = new LoginInputData("Test", "wrongpassword");
        LoginDataAccessInterface dataAccessObject = new SQLiteDataAccessObject();

        User testUser = new User("Test", "testpassword");
        dataAccessObject.save(testUser);

        LoginOutputBoundary failurePresenter = new LoginOutputBoundary() {
            @Override
            public void prepareSuccessView(LoginOutputData loginOutputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                assertEquals("Incorrect password.", errorMessage);
            }
        };

        LoginInteractor interactor = new LoginInteractor(failurePresenter, dataAccessObject);
        interactor.execute(inputData);

        dataAccessObject.remove(testUser.getUsername());

    }

}
