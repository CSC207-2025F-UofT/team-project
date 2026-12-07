package adapters.saveUser;

import adapters.taskbar.TaskbarViewModel;
import org.junit.jupiter.api.Test;
import uses.saveUser.SaveUserOutputData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SaveUserPresenterTest {
    private final TaskbarViewModel viewModel = new TaskbarViewModel();
    private final SaveUserPresenter presenter = new SaveUserPresenter(viewModel);

    @Test
    void successShowsSavedMessage() {
        List<Object> published = new ArrayList<>();
        viewModel.addPropertyChangeListener(event -> published.add(event.getNewValue()));

        presenter.prepareSuccessView(new SaveUserOutputData("alice"));

        assertEquals(SaveUserPresenter.SAVED_MESSAGE, viewModel.getState().getMessage());
        assertEquals("alice", viewModel.getState().getUsername());
        assertEquals("", viewModel.getState().getError());
        assertEquals(1, published.size());
    }

    @Test
    void failureShowsErrorAndClearsOldMessage() {
        presenter.prepareSuccessView(new SaveUserOutputData("alice"));

        presenter.prepareFailView("Could not save.");

        assertEquals("Could not save.", viewModel.getState().getError());
        assertEquals("", viewModel.getState().getMessage());
        assertEquals("alice", viewModel.getState().getUsername());
    }
}
