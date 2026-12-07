package interface_adapter.cancel_quest;

import interface_adapter.dashboard.DashboardViewModel;
import org.junit.jupiter.api.Test;
import use_case.cancel_quest.CancelQuestOutputData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CancelQuestPresenterTest {

    @Test
    void successShowsMessage() {
        DashboardViewModel viewModel = new DashboardViewModel();
        new CancelQuestPresenter(viewModel).prepareSuccessView(new CancelQuestOutputData("1"));
        assertEquals("Quest cancelled. No EXP this time.", viewModel.getState().getMessage());
        assertNull(viewModel.getState().getErrorMessage());
    }

    @Test
    void failShowsError() {
        DashboardViewModel viewModel = new DashboardViewModel();
        new CancelQuestPresenter(viewModel).prepareFailView("This quest is already completed.");
        assertEquals("This quest is already completed.", viewModel.getState().getErrorMessage());
        assertNull(viewModel.getState().getMessage());
    }

    @Test
    void controllerUsesLoggedInUser() {
        List<String> calls = new ArrayList<>();
        new CancelQuestController(input -> calls.add(input.getUsername() + "/" + input.getQuestId()),
                () -> "daniel").execute("1");
        assertEquals(List.of("daniel/1"), calls);
    }
}
