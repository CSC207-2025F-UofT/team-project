package interface_adapter.midterm;

import interface_adapter.ViewManagerModel;
import interface_adapter.hud.HudViewModel;
import interface_adapter.result.ResultViewModel;
import interface_adapter.talk_to_npc.TalkToNpcPresenter;
import use_case.midterm.MidtermAvailabilityOutputData;
import use_case.midterm.MidtermOutputBoundary;
import use_case.midterm.MidtermResultOutputData;
import use_case.midterm.StartMidtermOutputData;

import java.util.List;

/**
 * Shows what the midterm use case did: says whether there is a midterm
 * to sit here, fills in the midterm screen, refreshes the stats panel
 * once the paper is marked, and switches screens.
 */
public class MidtermPresenter implements MidtermOutputBoundary {

    private final MidtermViewModel midtermViewModel;
    private final MidtermEntryViewModel midtermEntryViewModel;
    private final HudViewModel hudViewModel;
    private final ViewManagerModel viewManagerModel;
    private final String gameViewName;
    private final ResultViewModel resultViewModel;

    /**
     * @param gameViewName the card name of the game screen, passed in by
     *                     AppBuilder so this presenter does not depend on the view layer
     */
    public MidtermPresenter(MidtermViewModel midtermViewModel,
                            MidtermEntryViewModel midtermEntryViewModel,
                            HudViewModel hudViewModel, ViewManagerModel viewManagerModel,
                            String gameViewName, ResultViewModel resultViewModel) {
        this.midtermViewModel = midtermViewModel;
        this.midtermEntryViewModel = midtermEntryViewModel;
        this.hudViewModel = hudViewModel;
        this.viewManagerModel = viewManagerModel;
        this.gameViewName = gameViewName;
        this.resultViewModel = resultViewModel;
    }

    @Override
    public void prepareAvailabilityView(MidtermAvailabilityOutputData outputData) {
        MidtermEntryState state = new MidtermEntryState();
        state.setAtExamCentre(outputData.isAtExamCentre());
        state.setAlreadySat(outputData.isAlreadySat());
        midtermEntryViewModel.setState(state);
        midtermEntryViewModel.firePropertyChanged();
    }

    @Override
    public void prepareMemorizeView(StartMidtermOutputData outputData) {
        // Start from a fresh state so nothing is left over from the
        // last midterm.
        MidtermState state = new MidtermState();
        state.setWords(outputData.getWords());
        state.setSecondsToMemorize(outputData.getSecondsToMemorize());
        state.setCheatSheetWords(outputData.getCheatSheetWords());
        midtermViewModel.setState(state);
        midtermViewModel.firePropertyChanged();

        viewManagerModel.show(midtermViewModel.getViewName());
    }

    @Override
    public void prepareResultView(MidtermResultOutputData outputData) {
        // Update the HUD with the stats, day and time blocks after the midterm.
        hudViewModel.showStats(outputData.getDay(), outputData.getRemainingTimeBlocks(),
                outputData.getEnergy(), outputData.getSanity(), outputData.getAcademicSurvival(),
                outputData.getMoney());

        if (outputData.isGameOver()) {
            // The midterm screen is skipped, so carry the result over to the result screen.
            resultViewModel.showFinishedGame(outputData.getStatus(), outputData.getEnergy(),
                    outputData.getSanity(), outputData.getAcademicSurvival(), outputData.getMessage());
            viewManagerModel.show(resultViewModel.getViewName());
            return;
        }

        String message = outputData.getMessage();
        String missed = describeMissedWords(outputData.getMissedWords());
        if (!missed.isEmpty()) {
            message = message + "\n\n" + missed;
        }
        if (outputData.isDayEnded()) {
            // The same sentence a conversation uses when it ends the day.
            message = message + "\n\n" + TalkToNpcPresenter.dayEndedText(outputData.getDay());
        }

        MidtermState state = midtermViewModel.getState();
        state.setFinished(true);
        state.setResultMessage(message);
        midtermViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        // If the player is in the middle of a midterm, there is no button
        // to leave with. So show the problem as the result, which brings
        // the leave button up, and they are never stuck in the exam room.
        MidtermState state = midtermViewModel.getState();
        boolean midtermOnScreen = midtermViewModel.getViewName().equals(viewManagerModel.getState());
        if (midtermOnScreen && !state.isFinished()) {
            state.setFinished(true);
            state.setResultMessage(errorMessage);
            midtermViewModel.firePropertyChanged();
            return;
        }

        // Anywhere else, the game screen's error popup shows it.
        hudViewModel.showError(errorMessage);
    }

    @Override
    public void prepareGameView() {
        viewManagerModel.show(gameViewName);
    }

    /** "You missed: matrix, rubric." or nothing if every word was remembered. */
    private String describeMissedWords(List<String> missedWords) {
        if (missedWords.isEmpty()) {
            return "";
        }
        String text = "You missed: ";
        for (int i = 0; i < missedWords.size(); i++) {
            if (i > 0) {
                text = text + ", ";
            }
            text = text + missedWords.get(i);
        }
        return text + ".";
    }
}
