package interface_adapter.star_quest;

import interface_adapter.dashboard.DashboardViewModel;
import org.junit.jupiter.api.Test;
import use_case.star_quest.StarQuestOutputData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StarQuestPresenterTest {

    @Test
    void successClearsOldErrorWithoutAMessage() {
        DashboardViewModel viewModel = new DashboardViewModel();
        viewModel.getState().setErrorMessage("old error");
        new StarQuestPresenter(viewModel).prepareSuccessView(new StarQuestOutputData("1", "Try pho", true));
        assertNull(viewModel.getState().getErrorMessage());
        assertNull(viewModel.getState().getMessage());
    }

    @Test
    void failShowsError() {
        DashboardViewModel viewModel = new DashboardViewModel();
        new StarQuestPresenter(viewModel).prepareFailView("This quest no longer exists.");
        assertEquals("This quest no longer exists.", viewModel.getState().getErrorMessage());
    }

    @Test
    void controllerUsesLoggedInUser() {
        List<String> calls = new ArrayList<>();
        new StarQuestController(input -> calls.add(input.getUsername() + "/" + input.getQuestId()
                + "/" + input.isStarred()), () -> "daniel").execute("1", true);
        assertEquals(List.of("daniel/1/true"), calls);
    }
}
