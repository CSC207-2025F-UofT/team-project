package interface_adapter.midterm;

import entity.GameStatus;
import interface_adapter.ViewManagerModel;
import interface_adapter.hud.HudState;
import interface_adapter.hud.HudViewModel;
import interface_adapter.result.ResultState;
import interface_adapter.result.ResultViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.midterm.MidtermAvailabilityOutputData;
import use_case.midterm.MidtermResultOutputData;
import use_case.midterm.StartMidtermOutputData;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MidtermPresenterTest {

    /** Remembers every property change it hears: the name and the new value. */
    private static class RecordingListener implements PropertyChangeListener {
        private final List<String> propertyNames = new ArrayList<String>();
        private final List<Object> newValues = new ArrayList<Object>();

        @Override
        public void propertyChange(PropertyChangeEvent evt) {
            propertyNames.add(evt.getPropertyName());
            newValues.add(evt.getNewValue());
        }
    }

    private MidtermViewModel midtermViewModel;
    private MidtermEntryViewModel midtermEntryViewModel;
    private HudViewModel hudViewModel;
    private ViewManagerModel viewManagerModel;
    private ResultViewModel resultViewModel;
    private RecordingListener midtermListener;
    private RecordingListener entryListener;
    private RecordingListener hudListener;
    private MidtermPresenter presenter;

    @BeforeEach
    void setUp() {
        midtermViewModel = new MidtermViewModel();
        midtermEntryViewModel = new MidtermEntryViewModel();
        hudViewModel = new HudViewModel();
        viewManagerModel = new ViewManagerModel();
        resultViewModel = new ResultViewModel();

        midtermListener = new RecordingListener();
        midtermViewModel.addPropertyChangeListener(midtermListener);
        entryListener = new RecordingListener();
        midtermEntryViewModel.addPropertyChangeListener(entryListener);
        hudListener = new RecordingListener();
        hudViewModel.addPropertyChangeListener(hudListener);

        presenter = new MidtermPresenter(midtermViewModel, midtermEntryViewModel, hudViewModel,
                viewManagerModel, "game", resultViewModel);
    }

    private static List<String> listOf(String... items) {
        List<String> list = new ArrayList<String>();
        for (int i = 0; i < items.length; i++) {
            list.add(items[i]);
        }
        return list;
    }

    /** A paper of three words (enough for the presenter) with 12 seconds to learn it. */
    private StartMidtermOutputData makePaper() {
        return new StartMidtermOutputData(listOf("matrix", "rubric", "lemma"), 12, listOf("matrix"));
    }

    /** A pass in the middle of Day 3 that leaves two time blocks. */
    private MidtermResultOutputData makeResult(List<String> missedWords, GameStatus status,
                                               boolean dayEnded) {
        int day = 3;
        int blocks = 2;
        if (dayEnded) {
            day = 4;
            blocks = 3;
        }
        return new MidtermResultOutputData(5, 8, missedWords, "You remembered 5 of the 8 words.",
                90, 80, 55, 40, day, blocks, status, dayEnded);
    }

    // ---------- the "Sit the midterm" button ----------

    @Test
    void saysWhetherThereIsAMidtermToSitHere() {
        presenter.prepareAvailabilityView(new MidtermAvailabilityOutputData(true, false));

        assertTrue(midtermEntryViewModel.getState().isAtExamCentre());
        assertFalse(midtermEntryViewModel.getState().isAlreadySat());
        assertEquals(1, entryListener.propertyNames.size());
    }

    @Test
    void saysWhenTodaysMidtermHasBeenSat() {
        presenter.prepareAvailabilityView(new MidtermAvailabilityOutputData(true, true));

        assertTrue(midtermEntryViewModel.getState().isAlreadySat());
    }

    // ---------- sitting down ----------

    @Test
    void sittingDownFillsInThePaperAndShowsTheMidtermScreen() {
        presenter.prepareMemorizeView(makePaper());

        MidtermState state = midtermViewModel.getState();
        assertEquals(3, state.getWords().size());
        assertEquals("matrix", state.getWords().get(0));
        assertEquals(12, state.getSecondsToMemorize());
        assertEquals(1, state.getCheatSheetWords().size());
        assertFalse(state.isFinished());
        assertEquals("midterm", viewManagerModel.getState());
        assertEquals(1, midtermListener.propertyNames.size());
    }

    @Test
    void aSecondMidtermStartsFromAFreshState() {
        presenter.prepareMemorizeView(makePaper());
        presenter.prepareResultView(makeResult(new ArrayList<String>(), GameStatus.IN_PROGRESS, false));

        presenter.prepareMemorizeView(makePaper());

        assertFalse(midtermViewModel.getState().isFinished());
        assertEquals("", midtermViewModel.getState().getResultMessage());
    }

    // ---------- the result ----------

    @Test
    void theResultUpdatesTheStatsPanel() {
        presenter.prepareMemorizeView(makePaper());

        presenter.prepareResultView(makeResult(new ArrayList<String>(), GameStatus.IN_PROGRESS, false));

        HudState hud = hudViewModel.getState();
        assertEquals(90, hud.getEnergy());
        assertEquals(80, hud.getSanity());
        assertEquals(55, hud.getAcademicSurvival());
        assertEquals(40, hud.getMoney());
        assertEquals(3, hud.getDay());
        assertEquals(2, hud.getRemainingTimeBlocks());
    }

    @Test
    void theResultKeepsTheRestOfTheStatsPanelAsItWas() {
        HudState before = new HudState();
        before.setTotalDays(7);
        before.setForecast(listOf("Rain, 3 to 11 °C", "Snow, -6 to -2 °C", "Clear, 1 to 5 °C"));
        hudViewModel.setState(before);

        presenter.prepareResultView(makeResult(new ArrayList<String>(), GameStatus.IN_PROGRESS, false));

        assertEquals(7, hudViewModel.getState().getTotalDays());
        assertEquals("Clear, 1 to 5 °C", hudViewModel.getState().getTodayWeather());
    }

    @Test
    void theResultIsShownOnTheMidtermScreen() {
        presenter.prepareMemorizeView(makePaper());

        presenter.prepareResultView(makeResult(new ArrayList<String>(), GameStatus.IN_PROGRESS, false));

        assertTrue(midtermViewModel.getState().isFinished());
        assertEquals("You remembered 5 of the 8 words.", midtermViewModel.getState().getResultMessage());
        assertEquals("midterm", viewManagerModel.getState());
    }

    @Test
    void theResultListsTheMissedWords() {
        presenter.prepareMemorizeView(makePaper());

        presenter.prepareResultView(makeResult(listOf("rubric", "lemma"), GameStatus.IN_PROGRESS, false));

        assertEquals("You remembered 5 of the 8 words.\n\nYou missed: rubric, lemma.",
                midtermViewModel.getState().getResultMessage());
    }

    @Test
    void theResultSaysWhenTheMidtermEndedTheDay() {
        presenter.prepareMemorizeView(makePaper());

        presenter.prepareResultView(makeResult(listOf("lemma"), GameStatus.IN_PROGRESS, true));

        String message = midtermViewModel.getState().getResultMessage();
        assertTrue(message.startsWith("You remembered 5 of the 8 words.\n\nYou missed: lemma."));
        assertTrue(message.endsWith("Day 4 begins."));
        assertEquals(4, hudViewModel.getState().getDay());
    }

    @Test
    void losingTheGameGoesToTheResultScreen() {
        presenter.prepareMemorizeView(makePaper());
        MidtermResultOutputData lost = new MidtermResultOutputData(0, 8, listOf("matrix"),
                "You remembered 0 of the 8 words.", 90, 0, 40, 40, 3, 3, GameStatus.LOST, false);

        presenter.prepareResultView(lost);

        assertEquals("result", viewManagerModel.getState());
        ResultState result = resultViewModel.getState();
        assertFalse(result.isWon());
        assertEquals(ResultState.STAT_ZERO_TEXT, result.getMessage());
        assertEquals("You remembered 0 of the 8 words.", result.getLastEvent());
        // The stats panel still shows the final numbers.
        assertEquals(0, hudViewModel.getState().getSanity());
    }

    // ---------- problems ----------

    @Test
    void aProblemBeforeTheMidtermGoesToTheErrorPopup() {
        viewManagerModel.setState("game");

        presenter.prepareFailView("You have already sat today's midterm.");

        assertEquals(1, hudListener.propertyNames.size());
        assertEquals("error", hudListener.propertyNames.get(0));
        assertEquals("You have already sat today's midterm.", hudListener.newValues.get(0));
        assertFalse(midtermViewModel.getState().isFinished());
    }

    @Test
    void aProblemInTheMiddleOfAMidtermLetsThePlayerLeave() {
        presenter.prepareMemorizeView(makePaper());

        presenter.prepareFailView("That is not the paper you were given.");

        assertTrue(midtermViewModel.getState().isFinished());
        assertEquals("That is not the paper you were given.",
                midtermViewModel.getState().getResultMessage());
        assertTrue(hudListener.propertyNames.isEmpty());
    }

    @Test
    void aProblemAfterTheResultDoesNotReplaceTheResult() {
        presenter.prepareMemorizeView(makePaper());
        presenter.prepareResultView(makeResult(new ArrayList<String>(), GameStatus.IN_PROGRESS, true));
        int hudChangesBefore = hudListener.propertyNames.size();

        presenter.prepareFailView("Autosave failed. Please save manually.");

        assertTrue(midtermViewModel.getState().getResultMessage().startsWith("You remembered 5"));
        assertEquals(hudChangesBefore + 1, hudListener.propertyNames.size());
        assertEquals("error", hudListener.propertyNames.get(hudChangesBefore));
    }

    // ---------- leaving ----------

    @Test
    void leavingGoesBackToTheGameScreen() {
        presenter.prepareMemorizeView(makePaper());

        presenter.prepareGameView();

        assertEquals("game", viewManagerModel.getState());
    }
}
