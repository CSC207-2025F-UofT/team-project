package use_case.signup;

import data_access.SQLiteDataAccessObject;
import entity.User;
import org.junit.jupiter.api.Test;
import use_case.login.LoginDataAccessInterface;
import use_case.login.LoginInputData;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;

import static org.junit.jupiter.api.Assertions.*;

public class SignupInteractorTest {

    @Test
    void successTest() {
        SignupInputData inputData = new SignupInputData("Test", "testpassword");
        SignupDataAccessInterface dataAccessObject = new SQLiteDataAccessObject();

        SignupOutputBoundary successPresenter = new SignupOutputBoundary() {
            @Override
            public void prepareSuccessView() {
                assertTrue(dataAccessObject.existsByName("Test"));
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Use case failure is unexpected.");
            }
        };

        SignupInteractor interactor = new SignupInteractor(successPresenter, dataAccessObject);
        interactor.execute(inputData);

        dataAccessObject.remove("Test");
    }

    @Test
    void usernameExistsTest() {
        SignupDataAccessInterface dataAccessObject = new SQLiteDataAccessObject();
        User testUser = new User("Test", "testpassword");
        dataAccessObject.save(testUser);

        SignupInputData inputData = new SignupInputData("Test", "testpassword");

        SignupOutputBoundary failurePresenter = new SignupOutputBoundary() {
            @Override
            public void prepareSuccessView() {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                assertEquals("Account with that username already exists.", errorMessage);
            }
        };

        SignupInteractor interactor = new SignupInteractor(failurePresenter, dataAccessObject);
        interactor.execute(inputData);
    }
    @Test
    void emptyUsernameTest() {
        SignupInputData inputData = new SignupInputData("", "testpassword");
        SignupDataAccessInterface dataAccessObject = new SQLiteDataAccessObject();

        SignupOutputBoundary failurePresenter = new SignupOutputBoundary() {
            @Override
            public void prepareSuccessView() {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                assertEquals("Username cannot be empty.", errorMessage);
            }
        };

        SignupInteractor interactor = new SignupInteractor(failurePresenter, dataAccessObject);
        interactor.execute(inputData);

    }


    @Test
    void emptyPasswordTest() {
        SignupInputData inputData = new SignupInputData("Test", "");
        SignupDataAccessInterface dataAccessObject = new SQLiteDataAccessObject();

        SignupOutputBoundary failurePresenter = new SignupOutputBoundary() {
            @Override
            public void prepareSuccessView() {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                assertEquals("Password cannot be empty.", errorMessage);
            }
        };

        SignupInteractor interactor = new SignupInteractor(failurePresenter, dataAccessObject);
        interactor.execute(inputData);
    }

}
