package interface_adapter.past_times;

import entity.PuzzleType;
import interface_adapter.ViewManagerModel;
import interface_adapter.logged_in.LoggedInViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.view_past_times.DateRange;
import use_case.view_past_times.ViewPastTimesOutputData;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PastTimesPresenterTest {
    private PastTimesViewModel viewModel;
    private ViewManagerModel viewManagerModel;
    private PastTimesPresenter presenter;
    private int listenerCalls;

    @BeforeEach
    void setUp() {
        viewModel = new PastTimesViewModel();
        viewManagerModel = new ViewManagerModel();
        presenter = new PastTimesPresenter(viewModel, viewManagerModel);
        listenerCalls = 0;
        viewModel.addListener(state -> listenerCalls++);
    }

    @Test
    void successView_fillsRowsAndNotifiesListener() {
        List<ViewPastTimesOutputData.Entry> entries = List.of(
                new ViewPastTimesOutputData.Entry(LocalDate.of(2026, 11, 29), 14230, "R U"),
                new ViewPastTimesOutputData.Entry(LocalDate.of(2026, 11, 30), 83456, "F2 L2"));

        presenter.prepareSuccessView(
                new ViewPastTimesOutputData(PuzzleType.FOUR, DateRange.LAST_30_DAYS, entries));

        PastTimesState state = viewModel.getState();
        assertEquals(1, listenerCalls);
        assertEquals(PuzzleType.FOUR, state.getPuzzleType());
        assertEquals(DateRange.LAST_30_DAYS, state.getDateRange());
        assertEquals("", state.getErrorMsg());
        assertEquals(2, state.getRows().size());

        PastTimesState.Row first = state.getRows().get(0);
        assertEquals("2026-11-29", first.getDateText());
        assertEquals("14.23", first.getTimeText());
        assertEquals("R U", first.getScrambleText());
        assertEquals(14.23, first.getSeconds(), 1e-9);
        assertEquals("1:23.45", state.getRows().get(1).getTimeText());
    }

    @Test
    void failView_setsErrorAndClearsRows() {
        presenter.prepareSuccessView(new ViewPastTimesOutputData(PuzzleType.THREE, DateRange.ALL_TIME,
                List.of(new ViewPastTimesOutputData.Entry(LocalDate.of(2026, 11, 30), 14230, "R U"))));

        presenter.prepareFailView("You must be logged in to view past times.");

        PastTimesState state = viewModel.getState();
        assertEquals(2, listenerCalls);
        assertTrue(state.getRows().isEmpty());
        assertEquals("You must be logged in to view past times.", state.getErrorMsg());
    }

    @Test
    void switchToPastTimesView_resetsStateAndShowsView() {
        presenter.prepareSuccessView(new ViewPastTimesOutputData(PuzzleType.FOUR, DateRange.LAST_7_DAYS,
                List.of(new ViewPastTimesOutputData.Entry(LocalDate.of(2026, 11, 30), 14230, "R U"))));

        presenter.switchToPastTimesView();

        PastTimesState state = viewModel.getState();
        assertTrue(state.getRows().isEmpty());
        assertEquals("", state.getErrorMsg());
        assertEquals(PuzzleType.THREE, state.getPuzzleType());
        assertEquals(DateRange.ALL_TIME, state.getDateRange());
        assertEquals(PastTimesViewModel.VIEW_NAME, viewManagerModel.getActiveView());
        assertEquals(2, listenerCalls);
    }

    @Test
    void switchToLoggedInView_showsLoggedInView() {
        presenter.switchToLoggedInView();

        assertEquals(LoggedInViewModel.VIEW_NAME, viewManagerModel.getActiveView());
    }
}
