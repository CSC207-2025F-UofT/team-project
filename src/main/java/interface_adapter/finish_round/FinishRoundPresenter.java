package interface_adapter.finish_round;

import use_case.finish_round.FinishRoundOutputBoundary;
import use_case.finish_round.FinishRoundOutputData;

public class FinishRoundPresenter implements FinishRoundOutputBoundary {
    private final FinishRoundViewModel finishRoundViewModel;

    public FinishRoundPresenter(FinishRoundViewModel finishRoundViewModel){
        this.finishRoundViewModel = finishRoundViewModel;
    }

    @Override
    public void prepareSuccessView(FinishRoundOutputData data) {
        // TODO: work out what View is going to display FIRST
        // TODO: reset State
        FinishRoundState state = finishRoundViewModel.getState();
        state.setUsername(data.getUsername());
        state.setWon(data.isWon());
        state.setPointsChange(data.getPointsChange());
        state.setTotalPoints(data.getTotalPoints());
        state.setCurrentStreak(data.getStreak());
        state.setSaveWarning(data.isSaved() ? null : "Result was not saved");

        finishRoundViewModel.notifyStateChanged();
    }
}
