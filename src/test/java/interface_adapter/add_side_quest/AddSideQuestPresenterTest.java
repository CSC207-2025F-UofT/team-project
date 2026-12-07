package interface_adapter.add_side_quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import use_case.add_side_quest.AddSideQuestOutputData;

class AddSideQuestPresenterTest {
    private final AddSideQuestViewModel viewModel = new AddSideQuestViewModel();
    private final AddSideQuestPresenter presenter = new AddSideQuestPresenter(viewModel);
    private int fired;

    AddSideQuestPresenterTest() {
        viewModel.addPropertyChangeListener(event -> fired++);
    }

    @Test
    void successShowsNameAndXp() {
        presenter.prepareSuccessView(new AddSideQuestOutputData("7", "Feed the ducks", 40));

        AddSideQuestState state = viewModel.getState();
        assertEquals("Added \"Feed the ducks\"! It's worth 40 XP.", state.getSuccessMessage());
        assertEquals("7", state.getSavedQuestId());
        assertNull(state.getErrorMessage());
        assertEquals(1, fired);
    }

    @Test
    void failShowsTheError() {
        presenter.prepareFailView("Budget cannot be a negative value.");

        AddSideQuestState state = viewModel.getState();
        assertEquals("Budget cannot be a negative value.", state.getErrorMessage());
        assertNull(state.getSuccessMessage());
        assertNull(state.getSavedQuestId());
        assertEquals(1, fired);
    }
}
