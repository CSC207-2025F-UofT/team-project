
package interface_adapter.study_spot;

import entity.GameStatus;
import interface_adapter.ViewManagerModel;
import interface_adapter.hud.HudState;
import interface_adapter.hud.HudViewModel;
import interface_adapter.result.ResultState;
import interface_adapter.result.ResultViewModel;
import use_case.study_spot.StudySpotOutputBoundary;
import use_case.study_spot.StudySpotOutputData;

public class StudySpotPresenter implements StudySpotOutputBoundary {

    private final StudySpotViewModel studySpotViewModel;
    private final HudViewModel hudViewModel;
    private final ResultViewModel resultViewModel;
    private final ViewManagerModel viewManagerModel;

    public StudySpotPresenter(StudySpotViewModel studySpotViewModel, HudViewModel hudViewModel,
                              ResultViewModel resultViewModel, ViewManagerModel viewManagerModel) {

        this.studySpotViewModel = studySpotViewModel;
        this.hudViewModel = hudViewModel;
        this.resultViewModel = resultViewModel;
        this.viewManagerModel = viewManagerModel;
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

        StudySpotState state = new StudySpotState();

        state.setResult(output.getResult());
        state.setMessage(output.getMessage());
        state.setReactionTime(output.getReactionTime());

        studySpotViewModel.setState(state);
        studySpotViewModel.firePropertyChanged();

        if (output.getStatus() != GameStatus.IN_PROGRESS) {

            ResultState result = ResultState.forFinishedGame(
                    output.getStatus(),
                    output.getEnergy(),
                    output.getSanity(),
                    output.getAcademicSurvival()
            );

            result.setLastEvent(output.getMessage());

            resultViewModel.setState(result);
            resultViewModel.firePropertyChanged();

            viewManagerModel.setState(resultViewModel.getViewName()
            );

            viewManagerModel.firePropertyChanged();
            return;
        }

        viewManagerModel.setState(studySpotViewModel.getViewName()
        );

        viewManagerModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String error) {

        if (error.startsWith("Autosave failed.")) {
            hudViewModel.firePropertyChanged("error", error);
            return;
        }

        StudySpotState state = studySpotViewModel.getState();

        state.setError(error);

        studySpotViewModel.setState(state);
        studySpotViewModel.firePropertyChanged();
    }
}
