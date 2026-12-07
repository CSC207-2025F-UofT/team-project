package interface_adapter.complete_quest;

import interface_adapter.dashboard.DashboardViewModel;
import org.junit.jupiter.api.Test;
import use_case.complete_quest.CompleteQuestOutputData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CompleteQuestPresenterTest {

    @Test
    void successShowsExpAndLevelUp() {
        DashboardViewModel viewModel = new DashboardViewModel();
        viewModel.getState().setErrorMessage("old error");
        new CompleteQuestPresenter(viewModel).prepareSuccessView(
                new CompleteQuestOutputData("1", "Try pho", 40, 320, 2, true));

        assertEquals("Quest complete! +40 EXP · Level up! You're now level 2", viewModel.getState().getMessage());
        assertNull(viewModel.getState().getErrorMessage());
    }

    @Test
    void successWithoutLevelUp() {
        DashboardViewModel viewModel = new DashboardViewModel();
        new CompleteQuestPresenter(viewModel).prepareSuccessView(
                new CompleteQuestOutputData("1", "Try pho", 40, 40, 1, false));
        assertEquals("Quest complete! +40 EXP", viewModel.getState().getMessage());
    }

    @Test
    void failShowsError() {
        DashboardViewModel viewModel = new DashboardViewModel();
        viewModel.getState().setMessage("old message");
        new CompleteQuestPresenter(viewModel).prepareFailView("Too soon!");
        assertEquals("Too soon!", viewModel.getState().getErrorMessage());
        assertNull(viewModel.getState().getMessage());
    }

    @Test
    void promptJournalRemembersQuest() {
        DashboardViewModel viewModel = new DashboardViewModel();
        new CompleteQuestPresenter(viewModel).promptJournal("1");
        assertEquals("1", viewModel.getState().getJournalPromptQuestId());
    }

    @Test
    void controllerUsesLoggedInUser() {
        List<String> calls = new ArrayList<>();
        new CompleteQuestController(input -> calls.add(input.getUsername() + "/" + input.getQuestId()),
                () -> "daniel").execute("1");
        assertEquals(List.of("daniel/1"), calls);
    }
}
