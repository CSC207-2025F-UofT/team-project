package interface_adapter.talk_to_npc;

import interface_adapter.result.ResultState;
import interface_adapter.result.ResultViewModel;
import interface_adapter.ViewManagerModel;
import interface_adapter.hud.HudState;
import interface_adapter.hud.HudViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.talk_to_npc.ChooseOptionOutputData;
import use_case.talk_to_npc.NpcsHereOutputData;
import use_case.talk_to_npc.StartTalkOutputData;
import entity.GameStatus;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TalkToNpcPresenterTest {

    /** Remembers the name of every property change it hears. */
    private static class RecordingListener implements PropertyChangeListener {
        private final List<String> propertyNames = new ArrayList<String>();

        @Override
        public void propertyChange(PropertyChangeEvent evt) {
            propertyNames.add(evt.getPropertyName());
        }
    }

    private DialogueViewModel dialogueViewModel;
    private NpcsHereViewModel npcsHereViewModel;
    private HudViewModel hudViewModel;
    private ViewManagerModel viewManagerModel;
    private RecordingListener dialogueListener;
    private RecordingListener hudListener;
    private TalkToNpcPresenter presenter;
    private ResultViewModel resultViewModel;

    @BeforeEach
    void setUp() {
        dialogueViewModel = new DialogueViewModel();
        hudViewModel = new HudViewModel();
        viewManagerModel = new ViewManagerModel();

        dialogueListener = new RecordingListener();
        dialogueViewModel.addPropertyChangeListener(dialogueListener);
        hudListener = new RecordingListener();
        hudViewModel.addPropertyChangeListener(hudListener);
        resultViewModel = new ResultViewModel();

        npcsHereViewModel = new NpcsHereViewModel();
        presenter = new TalkToNpcPresenter(dialogueViewModel, npcsHereViewModel, hudViewModel,
                viewManagerModel, "game", resultViewModel);
    }

    /** A greeting from a vendor with two responses. */
    private StartTalkOutputData makeStartData() {
        List<String> optionIds = new ArrayList<String>();
        optionIds.add("be_nice");
        optionIds.add("be_rude");
        List<String> optionTexts = new ArrayList<String>();
        optionTexts.add("Be nice");
        optionTexts.add("Be rude");
        return new StartTalkOutputData("vendor", "Vendor", "greeting", "What'll it be?",
                optionIds, optionTexts);
    }

    @Test
    void npcsHereViewListsWhoCanBeTalkedTo() {
        RecordingListener npcsHereListener = new RecordingListener();
        npcsHereViewModel.addPropertyChangeListener(npcsHereListener);
        List<String> npcIds = new ArrayList<String>();
        npcIds.add("stressed_ta");
        List<String> npcNames = new ArrayList<String>();
        npcNames.add("Stressed TA");

        presenter.prepareNpcsHereView(new NpcsHereOutputData(npcIds, npcNames));

        NpcsHereState state = npcsHereViewModel.getState();
        assertEquals(1, state.getNpcIds().size());
        assertEquals("stressed_ta", state.getNpcIds().get(0));
        assertEquals("Stressed TA", state.getNpcNames().get(0));
        assertEquals(1, npcsHereListener.propertyNames.size());
    }

    @Test
    void npcsHereViewDoesNotSwitchScreens() {
        presenter.prepareNpcsHereView(
                new NpcsHereOutputData(new ArrayList<String>(), new ArrayList<String>()));

        // Looking around happens in the background on whatever screen is showing.
        assertEquals("", viewManagerModel.getState());
        assertEquals(0, npcsHereViewModel.getState().getNpcIds().size());
    }

    @Test
    void aBranchingResponseShowsTheNextNodeInsteadOfAResult() {
        presenter.prepareDialogueView(makeStartData());

        List<String> optionIds = new ArrayList<String>();
        optionIds.add("buy_snack");
        List<String> optionTexts = new ArrayList<String>();
        optionTexts.add("Buy a snack ($8)");
        presenter.prepareDialogueView(new StartTalkOutputData("vendor", "Vendor", "more",
                "There is a snack stand.", optionIds, optionTexts));

        DialogueState state = dialogueViewModel.getState();
        assertEquals("more", state.getNodeId());
        assertEquals("There is a snack stand.", state.getText());
        assertEquals(1, state.getOptionIds().size());
        assertFalse(state.isFinished());
        assertEquals("dialogue", viewManagerModel.getState());
    }

    @Test
    void dialogueViewFillsTheStateAndSwitchesToTheDialogueScreen() {
        presenter.prepareDialogueView(makeStartData());

        DialogueState state = dialogueViewModel.getState();
        assertEquals("vendor", state.getNpcId());
        assertEquals("Vendor", state.getNpcName());
        assertEquals("greeting", state.getNodeId());
        assertEquals("What'll it be?", state.getText());
        assertEquals(2, state.getOptionIds().size());
        assertEquals("be_rude", state.getOptionIds().get(1));
        assertEquals("Be rude", state.getOptionTexts().get(1));
        assertFalse(state.isFinished());

        assertEquals(1, dialogueListener.propertyNames.size());
        assertEquals("state", dialogueListener.propertyNames.get(0));
        assertEquals("dialogue", viewManagerModel.getState());
    }

    @Test
    void startingASecondConversationClearsTheOldResult() {
        presenter.prepareDialogueView(makeStartData());
        presenter.prepareResultView(new ChooseOptionOutputData("She smiles.", 95, 100, 50, 50,
                1, 2, "residence", GameStatus.IN_PROGRESS, false));

        presenter.prepareDialogueView(makeStartData());

        assertFalse(dialogueViewModel.getState().isFinished());
        assertEquals("", dialogueViewModel.getState().getResultMessage());
    }

    @Test
    void resultViewShowsTheMessageAndUpdatesTheStats() {
        // Pretend a new game already put Day 1 of 7 on the HUD.
        HudState before = new HudState();
        before.setDay(1);
        before.setTotalDays(7);
        before.setEnergy(100);
        before.setSanity(100);
        before.setAcademicSurvival(50);
        before.setMoney(50);
        hudViewModel.setState(before);
        presenter.prepareDialogueView(makeStartData());

        presenter.prepareResultView(new ChooseOptionOutputData("She glares.", 100, 90, 50, 50,
                1, 2, "residence", GameStatus.IN_PROGRESS, false));

        DialogueState state = dialogueViewModel.getState();
        assertTrue(state.isFinished());
        assertEquals("She glares.", state.getResultMessage());

        HudState after = hudViewModel.getState();
        assertEquals(100, after.getEnergy());
        assertEquals(90, after.getSanity());
        assertEquals(50, after.getAcademicSurvival());
        assertEquals(50, after.getMoney());
        // The day must not be wiped out by a stats update.
        assertEquals(1, after.getDay());
        assertEquals(7, after.getTotalDays());
        assertEquals(1, hudListener.propertyNames.size());
        assertEquals(2, after.getRemainingTimeBlocks());
    }

    @Test
    void resultViewStaysOnTheDialogueScreen() {
        presenter.prepareDialogueView(makeStartData());

        presenter.prepareResultView(new ChooseOptionOutputData("She glares.", 100, 90, 50, 50,
                1, 2, "residence", GameStatus.IN_PROGRESS, false));

        assertEquals("dialogue", viewManagerModel.getState());
    }

    @Test
    void resultViewSwitchesToLoseScreenWhenPlayerLost() {
        presenter.prepareResultView(new ChooseOptionOutputData("She glares.", 100, 0, 50, 50,
                1, 3, "residence", GameStatus.LOST, false));

        assertFalse(resultViewModel.getState().isWon());
        assertEquals(ResultState.STAT_ZERO_TEXT, resultViewModel.getState().getMessage());
        assertEquals(resultViewModel.getViewName(), viewManagerModel.getState());
    }

    @Test
    void resultScreenKeepsTheNpcsLastReply() {
        presenter.prepareResultView(new ChooseOptionOutputData("She glares.", 100, 0, 50, 50,
                1, 3, "residence", GameStatus.LOST, false));

        assertEquals("She glares.", resultViewModel.getState().getLastEvent());
    }

    @Test
    void failViewSetsTheErrorAndFiresTheErrorProperty() {
        presenter.prepareFailView("There is nobody here to talk to.");

        assertEquals("There is nobody here to talk to.", dialogueViewModel.getState().getErrorMessage());
        assertEquals(1, dialogueListener.propertyNames.size());
        assertEquals("error", dialogueListener.propertyNames.get(0));
        // A failure must not change which screen is showing.
        assertEquals("", viewManagerModel.getState());
    }

    @Test
    void gameViewSwitchesBackToTheGameScreen() {
        presenter.prepareDialogueView(makeStartData());

        presenter.prepareGameView();

        assertEquals("game", viewManagerModel.getState());
    }

    @Test
    void resultViewUpdatesHudWhenDayAutomaticallyAdvances(){
        HudState before = new HudState();
        before.setDay(1);
        before.setTotalDays(7);
        before.setRemainingTimeBlocks(1);
        before.setEnergy(50);
        hudViewModel.setState(before);

        presenter.prepareDialogueView(makeStartData());

        presenter.prepareResultView(new ChooseOptionOutputData("She smiles.", 70, 100, 50, 50,
                2, 3, "residence", GameStatus.IN_PROGRESS, true));

        HudState after = hudViewModel.getState();

        assertEquals(2, after.getDay());
        assertEquals(7, after.getTotalDays());
        assertEquals(3, after.getRemainingTimeBlocks());
        assertEquals(70, after.getEnergy());
        assertEquals(1, hudListener.propertyNames.size());
        assertEquals("She smiles.\n\n" + TalkToNpcPresenter.dayEndedText(2),
                dialogueViewModel.getState().getResultMessage());
    }

    @Test
    void resultMessageIsJustTheReplyWhenTheDayGoesOn() {
        presenter.prepareDialogueView(makeStartData());
        presenter.prepareResultView(new ChooseOptionOutputData("She smiles.", 95, 100, 50, 50,
                1, 2, "residence", GameStatus.IN_PROGRESS, false));

        assertEquals("She smiles.", dialogueViewModel.getState().getResultMessage());
    }

    @Test
    void resultViewSwitchesToWinScreenWhenPlayerWon(){
        presenter.prepareResultView(new ChooseOptionOutputData("She smiles.", 80, 90, 60, 50,
                7, 0, "residence", GameStatus.WON, false));

        assertTrue(resultViewModel.getState().isWon());
        assertEquals("You survived the week at UofT!", resultViewModel.getState().getMessage());
        assertEquals(resultViewModel.getViewName(), viewManagerModel.getState());
    }

    @Test
    void resultViewScreenSwitchesToLoseScreenWhenAcademicSurvivalIsBelowSixty(){
        presenter.prepareResultView(new ChooseOptionOutputData("She smiles.", 80, 90, 59, 50,
                7, 0, "residence", GameStatus.LOST, false));

        assertFalse(resultViewModel.getState().isWon());
        assertEquals("Your Academic Survival is below 60.", resultViewModel.getState().getMessage());
        assertEquals(resultViewModel.getViewName(), viewManagerModel.getState());
    }
}
