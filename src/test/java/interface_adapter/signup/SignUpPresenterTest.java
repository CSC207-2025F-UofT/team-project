package interface_adapter.SignUp;

import interface_adapter.ViewManagerModel;
import interface_adapter.ViewNames;
import use_case.sign_up.SignUpOutputData;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SignUpPresenterTest {

    private SignUpViewModel signUpViewModel;
    private ViewManagerModel viewManagerModel;
    private SignUpPresenter presenter;

    @BeforeEach
    void setup() {
        signUpViewModel = new SignUpViewModel();
        viewManagerModel = new ViewManagerModel();

        viewManagerModel.setState(ViewNames.SIGN_UP);

        presenter = new SignUpPresenter(
                signUpViewModel,
                viewManagerModel
        );
    }

    @Test
    void testSuccessfulSignup() {
        SignUpOutputData outputData = new SignUpOutputData(
                "123", "carmenl"
        );

        presenter.prepareSuccessView(outputData);

        assertTrue(signUpViewModel.getState().isSuccess());

        assertEquals("",
                signUpViewModel.getState().getErrorMessage());

        assertEquals(ViewNames.LOGIN,
                viewManagerModel.getState());
    }

    @Test
    void testFailedSignup() {
        presenter.prepareFailView("The username is already taken.");

        assertFalse(signUpViewModel.getState().isSuccess());

        assertEquals("The username is already taken.",
                signUpViewModel.getState().getErrorMessage());

        assertEquals(ViewNames.SIGN_UP,
                viewManagerModel.getState());
    }

    @Test
    void testErrorClearedAfterSuccess() {
        presenter.prepareFailView("Invalid password.");

        SignUpOutputData outputData = new SignUpOutputData(
                "123", "carmenl"
        );

        presenter.prepareSuccessView(outputData);

        assertTrue(signUpViewModel.getState().isSuccess());

        assertEquals("",
                signUpViewModel.getState().getErrorMessage());

        assertEquals(ViewNames.LOGIN,
                viewManagerModel.getState());
    }
}