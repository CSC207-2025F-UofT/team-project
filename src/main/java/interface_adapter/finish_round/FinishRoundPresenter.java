package interface_adapter.finish_round;

import interface_adapter.ViewManagerModel;
import use_case.finish_round.FinishRoundOutputBoundary;
import use_case.finish_round.FinishRoundOutputData;

/**
 * Presenter for the Finish Round use case
 */
public class FinishRoundPresenter implements FinishRoundOutputBoundary {
    private final FinishRoundViewModel finishRoundViewModel;
    private final ViewManagerModel viewManagerModel;

    public FinishRoundPresenter(FinishRoundViewModel finishRoundViewModel, ViewManagerModel viewManagerModel){
        this.finishRoundViewModel = finishRoundViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(FinishRoundOutputData data) {
        FinishRoundState state = finishRoundViewModel.getState();
        state.setUsername(data.getUsername());
        state.setWon(data.isWon());
        state.setPointsChange(data.getPointsChange());
        state.setTotalPoints(data.getTotalPoints());
        state.setCurrentStreak(data.getStreak());
        state.setSaveWarning(data.isSaved() ? null : "Result was not saved");
        state.setCorrectAnswer(data.getCorrectAnswer());
        state.setLandmark(data.getLandmark());

        finishRoundViewModel.notifyStateChanged();

        viewManagerModel.setState(FinishRoundViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}
