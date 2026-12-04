package interface_adapter.frisbee_game;

import use_case.frisbee_game.FrisbeeGameOutputBoundary;
import use_case.frisbee_game.FrisbeeGameOutputData;

public class FrisbeeGamePresenter
        implements FrisbeeGameOutputBoundary {

    private final FrisbeeGameViewModel viewModel;

    public FrisbeeGamePresenter(FrisbeeGameViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void presentGame(FrisbeeGameOutputData outputData) {
        FrisbeeGameState state = new FrisbeeGameState(
                outputData.getPetX(),
                outputData.getPetY(),
                outputData.getFrisbeeX(),
                outputData.getFrisbeeY(),
                outputData.isPaused(),
                outputData.isGameOver()
        );

        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }
}