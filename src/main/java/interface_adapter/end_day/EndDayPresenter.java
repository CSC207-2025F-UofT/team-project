package interface_adapter.end_day;

import entity.GameState;
import entity.GameStatus;
import interface_adapter.hud.HudState;
import interface_adapter.hud.HudViewModel;
import interface_adapter.ViewManagerModel;
import interface_adapter.result.ResultState;
import interface_adapter.result.ResultViewModel;
import use_case.end_day.EndDayOutputBoundary;
import use_case.end_day.EndDayOutputData;

public class EndDayPresenter implements EndDayOutputBoundary {

    private final HudViewModel hudViewModel;
    private final ResultViewModel resultViewModel;
    private final ViewManagerModel viewManagerModel;

    public EndDayPresenter(HudViewModel hudViewModel, ResultViewModel resultViewModel, ViewManagerModel viewManagerModel){
        this.hudViewModel = hudViewModel;
        this.resultViewModel = resultViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(EndDayOutputData outputData){
        HudState state = new HudState(hudViewModel.getState());

        state.setDay(outputData.getDay());
        state.setTotalDays(GameState.TOTAL_DAYS);
        state.setEnergy(outputData.getEnergy());
        state.setSanity(outputData.getSanity());
        state.setAcademicSurvival(outputData.getAcademicSurvival());
        state.setMoney(outputData.getMoney());
        state.setRemainingTimeBlocks(outputData.getRemainingTimeBlocks());

        hudViewModel.setState(state);
        hudViewModel.firePropertyChanged();

        if (outputData.getStatus() != GameStatus.IN_PROGRESS){
            ResultState resultState = ResultState.forFinishedGame(outputData.getStatus(),
                    outputData.getEnergy(), outputData.getSanity(), outputData.getAcademicSurvival());
            resultViewModel.setState(resultState);
            resultViewModel.firePropertyChanged();
            viewManagerModel.setState(resultViewModel.getViewName());
            viewManagerModel.firePropertyChanged();
        }
    }

    @Override
    public void prepareFailView(String error){
        hudViewModel.firePropertyChanged("error", error);
    }
}
