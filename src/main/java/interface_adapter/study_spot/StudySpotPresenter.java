package interface_adapter.study_spot;

import entity.GameStatus;
import interface_adapter.ViewManagerModel;
import interface_adapter.hud.HudViewModel;
import interface_adapter.result.ResultViewModel;
import interface_adapter.talk_to_npc.TalkToNpcPresenter;
import use_case.AutoSave;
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

        viewManagerModel.show(studySpotViewModel.getViewName());
    }

    @Override
    public void prepareSuccessView(StudySpotOutputData output) {
        hudViewModel.showStats(output.getDay(), output.getRemainingTimeBlocks(), output.getEnergy(),
                output.getSanity(), output.getAcademicSurvival(), output.getMoney());

        if (output.getStatus() != GameStatus.IN_PROGRESS) {
            // The race screen is skipped, so carry the result over to the result screen.
            resultViewModel.showFinishedGame(output.getStatus(), output.getEnergy(),
                    output.getSanity(), output.getAcademicSurvival(), output.getMessage());
            viewManagerModel.show(resultViewModel.getViewName());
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
        if (!raceOnScreen || AutoSave.FAILED_MESSAGE.equals(error)) {
            hudViewModel.showError(error);
            return;
        }

        StudySpotState state = studySpotViewModel.getState();
        state.setError(error);
        studySpotViewModel.firePropertyChanged();
    }

    @Override
    public void prepareGameView() {
        viewManagerModel.show(gameViewName);
    }
}
