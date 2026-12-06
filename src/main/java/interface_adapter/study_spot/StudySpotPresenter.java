package interface_adapter.study_spot;

import entity.GameStatus;
import interface_adapter.ViewManagerModel;
import interface_adapter.hud.HudState;
import interface_adapter.hud.HudViewModel;
import interface_adapter.result.ResultState;
import interface_adapter.result.ResultViewModel;
import interface_adapter.talk_to_npc.TalkToNpcPresenter;
import use_case.study_spot.StudySpotOutputBoundary;
import use_case.study_spot.StudySpotOutputData;

/**
 * Shows what the Robarts race use case did: says whether there is a race
 * to play here, opens the race screen, refreshes the stats panel once
 * the race is judged, and switches screens.
 */
public class StudySpotPresenter implements StudySpotOutputBoundary {

    private final StudySpotViewModel studySpotViewModel;
    private final StudySpotEntryViewModel studySpotEntryViewModel;
    private final HudViewModel hudViewModel;
    private final ResultViewModel resultViewModel;
    private final ViewManagerModel viewManagerModel;
    private final String gameViewName;

    /**
     * @param gameViewName the card name of the game screen, passed in by
     *                     AppBuilder so this presenter does not depend on the view layer
     */
    public StudySpotPresenter(StudySpotViewModel studySpotViewModel,
                              StudySpotEntryViewModel studySpotEntryViewModel,
                              HudViewModel hudViewModel, ResultViewModel resultViewModel,
                              ViewManagerModel viewManagerModel, String gameViewName) {
        this.studySpotViewModel = studySpotViewModel;
        this.studySpotEntryViewModel = studySpotEntryViewModel;
        this.hudViewModel = hudViewModel;
        this.resultViewModel = resultViewModel;
        this.viewManagerModel = viewManagerModel;
        this.gameViewName = gameViewName;
    }

    @Override
    public void prepareAvailabilityView(boolean atRobarts) {
        studySpotEntryViewModel.setState(atRobarts);
        studySpotEntryViewModel.firePropertyChanged();
    }

    @Override
    public void prepareRaceView() {
        // Start from a fresh state so nothing is left over from the last race.
        studySpotViewModel.setState(new StudySpotState());
        studySpotViewModel.firePropertyChanged();

        viewManagerModel.setState(studySpotViewModel.getViewName());
        viewManagerModel.firePropertyChanged();
    }

    @Override
    public void prepareSuccessView(StudySpotOutputData output) {
        HudState hud = new HudState(hudViewModel.getState());
        hud.setEnergy(output.getEnergy());
        hud.setSanity(output.getSanity());
        hud.setAcademicSurvival(output.getAcademicSurvival());
        hud.setMoney(output.getMoney());
        hud.setDay(output.getDay());
        hud.setRemainingTimeBlocks(output.getRemainingTimeBlocks());
        hudViewModel.setState(hud);
        hudViewModel.firePropertyChanged();

        if (output.getStatus() != GameStatus.IN_PROGRESS) {
            ResultState result = ResultState.forFinishedGame(output.getStatus(), output.getEnergy(),
                    output.getSanity(), output.getAcademicSurvival());
            // The race screen is skipped, so carry the result over to the result screen.
            result.setLastEvent(output.getMessage());
            resultViewModel.setState(result);
            resultViewModel.firePropertyChanged();
            viewManagerModel.setState(resultViewModel.getViewName());
            viewManagerModel.firePropertyChanged();
            return;
        }

        String message = output.getMessage();
        if (output.isDayEnded()) {
            // The same sentence a conversation uses when it ends the day.
            message = message + " " + TalkToNpcPresenter.dayEndedText(output.getDay());
        }

        StudySpotState state = new StudySpotState();
        state.setResult(output.getResult());
        state.setMessage(message);
        state.setReactionTime(output.getReactionTime());
        studySpotViewModel.setState(state);
        studySpotViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String error) {
        // On the race screen the problem is shown there. Anywhere else,
        // and for a failed autosave, the game screen's error popup shows it.
        boolean raceOnScreen = studySpotViewModel.getViewName().equals(viewManagerModel.getState());
        if (!raceOnScreen || error.startsWith("Autosave failed.")) {
            hudViewModel.firePropertyChanged("error", error);
            return;
        }

        StudySpotState state = studySpotViewModel.getState();
        state.setError(error);
        studySpotViewModel.firePropertyChanged();
    }

    @Override
    public void prepareGameView() {
        viewManagerModel.setState(gameViewName);
        viewManagerModel.firePropertyChanged();
    }
}
