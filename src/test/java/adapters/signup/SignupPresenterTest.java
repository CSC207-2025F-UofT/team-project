package adapters.signup;

import adapters.ViewManagerModel;
import adapters.taskbar.TaskbarViewModel;
import org.junit.jupiter.api.Test;
import uses.signup.SignupOutputData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SignupPresenterTest {
    private final SignupViewModel signupViewModel = new SignupViewModel();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final TaskbarViewModel taskbarViewModel = new TaskbarViewModel();
    private final SignupPresenter presenter =
            new SignupPresenter(signupViewModel, viewManagerModel, taskbarViewModel, "next");

    @Test
    void successSwitchesToNextView() {
        Object[] shown = new Object[1];
        viewManagerModel.addPropertyChangeListener(event -> shown[0] = event.getNewValue());

        presenter.prepareSuccessView(new SignupOutputData("alice"));

        assertEquals("next", shown[0]);
    }

    @Test
    void successShowsUsernameInTaskbar() {
        presenter.prepareSuccessView(new SignupOutputData("alice"));

        assertEquals("alice", taskbarViewModel.getState().getUsername());
    }

    @Test
    void successPublishesFreshState() {
        List<Object> published = new ArrayList<>();
        signupViewModel.addPropertyChangeListener(event -> published.add(event.getNewValue()));
        presenter.prepareFailView("Username taken.");

        presenter.prepareSuccessView(new SignupOutputData("alice"));

        assertEquals(2, published.size());
        assertNull(signupViewModel.getState().getUsernameError());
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
