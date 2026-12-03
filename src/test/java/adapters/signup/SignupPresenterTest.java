package adapters.signup;

import adapters.ViewManagerModel;
import org.junit.jupiter.api.Test;
import uses.signup.SignupOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SignupPresenterTest {
    private final SignupViewModel signupViewModel = new SignupViewModel();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final SignupPresenter presenter =
            new SignupPresenter(signupViewModel, viewManagerModel, "next");

    @Test
    void successSwitchesToNextView() {
        Object[] shown = new Object[1];
        viewManagerModel.addPropertyChangeListener(event -> shown[0] = event.getNewValue());

        presenter.prepareSuccessView(new SignupOutputData("alice"));

        assertEquals("next", shown[0]);
    }

    @Test
    void failureDropsEarlierErrors() {
        presenter.prepareFailView("Username taken.");
        presenter.prepareFailView("Passwords must match.");

        assertNull(signupViewModel.getState().getUsernameError());
        assertEquals("Passwords must match.",
                signupViewModel.getState().getRepeatPasswordError());
    }
}
