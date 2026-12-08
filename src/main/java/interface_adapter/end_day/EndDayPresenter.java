package interface_adapter.end_day;

import entity.GameStatus;
import interface_adapter.ViewManagerModel;
import interface_adapter.hud.HudViewModel;
import interface_adapter.result.ResultViewModel;
import use_case.end_day.EndDayOutputBoundary;
import use_case.end_day.EndDayOutputData;

/**
 * Shows what ending the day did: the new day and stats, or the result
 * screen if that was the last day of the week.
 */
public class EndDayPresenter implements EndDayOutputBoundary {

    private final HudViewModel hudViewModel;
    private final ResultViewModel resultViewModel;
    private final ViewManagerModel viewManagerModel;

    public EndDayPresenter(HudViewModel hudViewModel, ResultViewModel resultViewModel, ViewManagerModel viewManagerModel) {
        this.hudViewModel = hudViewModel;
        this.resultViewModel = resultViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(EndDayOutputData outputData) {
        hudViewModel.showStats(outputData.getDay(), outputData.getRemainingTimeBlocks(),
                outputData.getEnergy(), outputData.getSanity(), outputData.getAcademicSurvival(),
                outputData.getMoney());

        if (outputData.getStatus() != GameStatus.IN_PROGRESS) {
            resultViewModel.showFinishedGame(outputData.getStatus(), outputData.getEnergy(),
                    outputData.getSanity(), outputData.getAcademicSurvival(), "");
            viewManagerModel.show(resultViewModel.getViewName());
        }
    }

    @Override
    public void prepareFailView(String error) {
        hudViewModel.showError(error);
    }
}
