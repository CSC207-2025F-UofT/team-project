
package interface_adapter.login;

import interface_adapter.ViewManagerModel;
import interface_adapter.ViewNames;
import use_case.login.LoginOutputData;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LoginPresenterTest {

    private LoginViewModel loginViewModel;
    private ViewManagerModel viewManagerModel;
    private LoginPresenter presenter;

    @BeforeEach
    void setup() {
        loginViewModel = new LoginViewModel();
        viewManagerModel = new ViewManagerModel();

        viewManagerModel.setState(ViewNames.LOGIN);

        presenter = new LoginPresenter(
                loginViewModel,
                viewManagerModel
        );
    }

    @Test
    void testSuccessfulLogin() {
        LoginOutputData outputData = new LoginOutputData(
                "123",
                "Sheep",
                "Carmen",
                "M5S1A1",
                "CA"
        );

        presenter.prepareSuccessView(outputData);

        assertTrue(loginViewModel.getState().isSuccess());

        assertEquals("Sheep",
                loginViewModel.getState().getUsername());

        assertEquals("",
                loginViewModel.getState().getErrorMessage());

        assertEquals(ViewNames.WELCOME,
                viewManagerModel.getState());
    }

    @Test
    void testFailedLogin() {
        presenter.prepareFailView(
                "Invalid username or password.");

        assertFalse(loginViewModel.getState().isSuccess());

        assertEquals("Invalid username or password.",
                loginViewModel.getState().getErrorMessage());

        assertEquals(ViewNames.LOGIN,
                viewManagerModel.getState());
    }

    @Test
    void testErrorClearedAfterSuccess() {
        presenter.prepareFailView(
                "Invalid username or password.");

        LoginOutputData outputData = new LoginOutputData(
                "123",
                "Sheep",
                "Carmen",
                "M5S1A1",
                "CA"
        );

        presenter.prepareSuccessView(outputData);

        assertTrue(loginViewModel.getState().isSuccess());

        assertEquals("",
                loginViewModel.getState().getErrorMessage());

        assertEquals(ViewNames.WELCOME,
                viewManagerModel.getState());
    }
}
