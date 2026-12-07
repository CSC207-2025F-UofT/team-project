package interface_adapter.daily_scramble;

import entity.PuzzleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.load_scramble.LoadScrambleOutputData;
import use_case.submit_solve.SubmitSolveOutputData;
import interface_adapter.ViewManagerModel;
import interface_adapter.logged_in.LoggedInViewModel;

import static org.junit.jupiter.api.Assertions.*;

class DailyScramblePresenterTest {
    private DailyScrambleViewModel viewModel;
    private DailyScramblePresenter presenter;
    private ViewManagerModel viewManagerModel;
    private int notifications;

    @BeforeEach
    void setUp() {
        viewModel = new DailyScrambleViewModel();
        viewManagerModel = new ViewManagerModel();
        presenter = new DailyScramblePresenter(viewModel, viewManagerModel);
        notifications = 0;
        viewModel.addListener(state -> notifications++);
    }

    @Test
    void switchToDailyScrambleView_resetsStateAndShowsView() {
        presenter.prepareScrambleView(new LoadScrambleOutputData(
                PuzzleType.THREE, "R U R' U'", LoadScrambleOutputData.NO_PREVIOUS_TIME));

        presenter.switchToDailyScrambleView();

        assertEquals(DailyScrambleState.Status.NOTHING_SELECTED, viewModel.getState().getStatus());
        assertEquals("", viewModel.getState().getScrambleText());
        assertEquals(DailyScrambleViewModel.VIEW_NAME, viewManagerModel.getActiveView());
        assertEquals(2, notifications);
    }

    @Test
    void switchToLoggedInView_showsLoggedInView() {
        presenter.switchToLoggedInView();

        assertEquals(LoggedInViewModel.VIEW_NAME, viewManagerModel.getActiveView());
    }

    @Test
    void formatTime_underOneMinute() {
        assertEquals("14.23", DailyScramblePresenter.formatTime(14230));
        assertEquals("0.05", DailyScramblePresenter.formatTime(59));   // truncates, does not round
    }


    @Test
    void formatTime_overOneMinute() {
        assertEquals("1:23.45", DailyScramblePresenter.formatTime(83456));
        assertEquals("5:02.07", DailyScramblePresenter.formatTime(302070));
    }

    @Test
    void scrambleView_setsReadyStateAndNotifies() {
        presenter.prepareScrambleView(new LoadScrambleOutputData(
                PuzzleType.THREE, "R U R' U'", LoadScrambleOutputData.NO_PREVIOUS_TIME));

        DailyScrambleState state = viewModel.getState();
        assertEquals(DailyScrambleState.Status.READY_TO_SOLVE, state.getStatus());
        assertEquals(PuzzleType.THREE, state.getPuzzleType());
        assertEquals("R U R' U'", state.getScrambleText());
        assertEquals("", state.getSolveTimeText());
        assertEquals(1, notifications);
    }

    @Test
    void alreadySolvedView_setsFormattedPreviousTime() {
        presenter.prepareAlreadySolvedView(new LoadScrambleOutputData(PuzzleType.TWO, "R U", 5000));

        DailyScrambleState state = viewModel.getState();
        assertEquals(DailyScrambleState.Status.ALREADY_SOLVED, state.getStatus());
        assertEquals("5.00", state.getSolveTimeText());
        assertEquals(1, notifications);
    }

    @Test
    void successView_setsFormattedSolveTime() {
        presenter.prepareSuccessView(new SubmitSolveOutputData(PuzzleType.THREE, 14230));

        DailyScrambleState state = viewModel.getState();
        assertEquals(DailyScrambleState.Status.SOLVE_SAVED, state.getStatus());
        assertEquals("14.23", state.getSolveTimeText());
        assertEquals(1, notifications);
    }

    @Test
    void failView_setsErrorAndKeepsScramble() {
        presenter.prepareScrambleView(new LoadScrambleOutputData(
                PuzzleType.THREE, "R U R' U'", LoadScrambleOutputData.NO_PREVIOUS_TIME));

        presenter.prepareFailView("Could not save your solve.");

        DailyScrambleState state = viewModel.getState();
        assertEquals(DailyScrambleState.Status.ERROR, state.getStatus());
        assertEquals("Could not save your solve.", state.getErrorMsg());
        assertEquals("R U R' U'", state.getScrambleText());
        assertEquals(2, notifications);
    }
}