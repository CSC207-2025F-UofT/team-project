package interface_adapter.view_dashboard;

import interface_adapter.dashboard.DashboardState;
import interface_adapter.dashboard.DashboardViewModel;
import org.junit.jupiter.api.Test;
import use_case.view_dashboard.QuestRow;
import use_case.view_dashboard.ViewDashboardOutputData;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ViewDashboardPresenterTest {

    private static final LocalDateTime NOV_24 = LocalDateTime.of(2026, 11, 24, 12, 0);

    @Test
    void turnsRowsIntoCardsAndSummary() {
        DashboardViewModel viewModel = new DashboardViewModel();
        new ViewDashboardPresenter(viewModel).prepareSuccessView(new ViewDashboardOutputData(
                List.of(new QuestRow("1", "Try pho", 40, NOV_24)),
                List.of(new QuestRow("2", "Visit a park", 20, NOV_24.plusDays(1)),
                        new QuestRow("3", "Read outside", 40, NOV_24)),
                List.of(new QuestRow("4", "Bouldering", 100, NOV_24)),
                60));

        DashboardState state = viewModel.getState();
        assertEquals("Try pho", state.getInProgress().get(0).getName());
        assertEquals("1", state.getInProgress().get(0).getQuestId());
        assertEquals("40 EXP · started Nov 24", state.getInProgress().get(0).getDetail());
        assertEquals("+20 EXP · Nov 25", state.getCompleted().get(0).getDetail());
        assertEquals("Cancelled Nov 24", state.getCancelled().get(0).getDetail());
        assertEquals("2 quests completed · 60 EXP earned", state.getSummary());
    }

    @Test
    void singularSummaryForOneQuest() {
        DashboardViewModel viewModel = new DashboardViewModel();
        new ViewDashboardPresenter(viewModel).prepareSuccessView(new ViewDashboardOutputData(
                List.of(), List.of(new QuestRow("2", "Visit a park", 20, NOV_24)), List.of(), 20));
        assertEquals("1 quest completed · 20 EXP earned", viewModel.getState().getSummary());
    }

    @Test
    void failShowsError() {
        DashboardViewModel viewModel = new DashboardViewModel();
        new ViewDashboardPresenter(viewModel).prepareFailView("Please log in to see your dashboard.");
        assertEquals("Please log in to see your dashboard.", viewModel.getState().getErrorMessage());
    }

    @Test
    void controllerUsesLoggedInUser() {
        List<String> usernames = new ArrayList<>();
        new ViewDashboardController(input -> usernames.add(input.getUsername()), () -> "daniel").execute();
        assertEquals(List.of("daniel"), usernames);
    }
}
