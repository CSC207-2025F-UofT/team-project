package interface_adapter.talk_to_npc;

import interface_adapter.ViewManagerModel;
import interface_adapter.hud.HudState;
import interface_adapter.hud.HudViewModel;
import interface_adapter.result.ResultState;
import interface_adapter.result.ResultViewModel;
import use_case.talk_to_npc.ChooseOptionOutputData;
import use_case.talk_to_npc.NpcsHereOutputData;
import use_case.talk_to_npc.StartTalkOutputData;
import use_case.talk_to_npc.TalkToNpcOutputBoundary;

/**
 * Shows what the talk use case did: lists who can be talked to, fills
 * in the dialogue screen, refreshes the stats panel after a response,
 * and switches screens.
 */
public class TalkToNpcPresenter implements TalkToNpcOutputBoundary {

    /** Added to the reply when that conversation used the day's last time block. */
    public static String dayEndedText(int newDay) {
        return "You ran out of time and went back to Residence to sleep (+20 Energy). Day "
                + newDay + " begins.";
    }

    private final DialogueViewModel dialogueViewModel;
    private final NpcsHereViewModel npcsHereViewModel;
    private final HudViewModel hudViewModel;
    private final ViewManagerModel viewManagerModel;
    private final String gameViewName;
    private final ResultViewModel resultViewModel;

    /**
     * @param gameViewName the card name of the game screen, passed in by
     *                     AppBuilder so this presenter does not depend on the view layer
     */
    public TalkToNpcPresenter(DialogueViewModel dialogueViewModel, NpcsHereViewModel npcsHereViewModel,
                              HudViewModel hudViewModel, ViewManagerModel viewManagerModel,
                              String gameViewName, ResultViewModel resultViewModel) {
        this.dialogueViewModel = dialogueViewModel;
        this.npcsHereViewModel = npcsHereViewModel;
        this.hudViewModel = hudViewModel;
        this.viewManagerModel = viewManagerModel;
        this.gameViewName = gameViewName;
        this.resultViewModel = resultViewModel;
    }

    @Override
    public void prepareNpcsHereView(NpcsHereOutputData outputData) {
        NpcsHereState state = new NpcsHereState();
        state.setNpcIds(outputData.getNpcIds());
        state.setNpcNames(outputData.getNpcNames());
        npcsHereViewModel.setState(state);
        npcsHereViewModel.firePropertyChanged();
    }

    @Override
    public void prepareDialogueView(StartTalkOutputData outputData) {
        // Start from a fresh state so nothing is left over from the
        // last conversation.
        DialogueState state = new DialogueState();
        state.setNpcId(outputData.getNpcId());
        state.setNpcName(outputData.getNpcName());
        state.setNodeId(outputData.getNodeId());
        state.setText(outputData.getText());
        state.setOptionIds(outputData.getOptionIds());
        state.setOptionTexts(outputData.getOptionTexts());
        dialogueViewModel.setState(state);
        dialogueViewModel.firePropertyChanged();

        viewManagerModel.setState(dialogueViewModel.getViewName());
        viewManagerModel.firePropertyChanged();
    }

    @Override
    public void prepareResultView(ChooseOptionOutputData outputData) {
        // Update the HUD with the latest game state after the response.
        HudState hudState = new HudState(hudViewModel.getState());
        hudState.setDay(outputData.getDay());
        hudState.setRemainingTimeBlocks(outputData.getRemainingTimeBlocks());
        hudState.setEnergy(outputData.getEnergy());
        hudState.setSanity(outputData.getSanity());
        hudState.setAcademicSurvival(outputData.getAcademicSurvival());
        hudState.setMoney(outputData.getMoney());
        hudViewModel.setState(hudState);
        hudViewModel.firePropertyChanged();

        if (outputData.isGameOver()) {
            ResultState resultState = ResultState.forFinishedGame(outputData.getStatus(),
                    outputData.getEnergy(), outputData.getSanity(), outputData.getAcademicSurvival());
            // The dialogue screen is skipped, so carry the reply over to the result screen.
            resultState.setLastEvent(outputData.getMessage());
            resultViewModel.setState(resultState);
            resultViewModel.firePropertyChanged();
            viewManagerModel.setState(resultViewModel.getViewName());
            viewManagerModel.firePropertyChanged();
            return;
        }

        String message = outputData.getMessage();
        if (outputData.isDayEnded()) {
            message = message + "\n\n" + dayEndedText(outputData.getDay());
        }
        DialogueState state = dialogueViewModel.getState();
        state.setFinished(true);
        state.setResultMessage(message);
        dialogueViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        if (errorMessage.startsWith("Autosave failed.")) {
            hudViewModel.firePropertyChanged("error", errorMessage);
            return;
        }

        DialogueState state = dialogueViewModel.getState();
        state.setErrorMessage(errorMessage);
        dialogueViewModel.firePropertyChanged(DialogueViewModel.ERROR_PROPERTY);
    }

    @Override
    public void prepareGameView() {
        viewManagerModel.setState(gameViewName);
        viewManagerModel.firePropertyChanged();
    }
}
