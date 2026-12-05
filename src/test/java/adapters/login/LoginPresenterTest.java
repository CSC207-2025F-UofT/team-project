package adapters.login;

import adapters.ViewManagerModel;
import org.junit.jupiter.api.Test;
import uses.login.LoginOutputData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class LoginPresenterTest {
    private final LoginViewModel loginViewModel = new LoginViewModel();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final LoginPresenter presenter =
            new LoginPresenter(loginViewModel, viewManagerModel, "next");

    @Test
    void successSwitchesToNextView() {
        presenter.prepareSuccessView(new LoginOutputData("alice", new HashMap<>()));

        assertEquals("next", viewManagerModel.getActiveView());
    }

    @Test
    void successPublishesFreshState() {
        List<Object> published = new ArrayList<>();
        loginViewModel.addPropertyChangeListener(event -> published.add(event.getNewValue()));
        presenter.prepareFailView("Password is incorrect.");

        presenter.prepareSuccessView(new LoginOutputData("alice", new HashMap<>()));

        assertEquals(2, published.size());
        assertNull(loginViewModel.getState().getUsernameError());
    }

    @Test
    void failurePublishesErrorMessage() {
        presenter.prepareFailView("Password is incorrect.");

        assertEquals("Password is incorrect.", loginViewModel.getState().getUsernameError());
    }
}
