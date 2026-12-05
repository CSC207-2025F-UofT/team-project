package interface_adapters.game_eval;

import entities.ComputerEval;
import usecases.evaluate_position.EvaluatePositionOutputBoundary;
import usecases.evaluate_position.EvaluatePositionOutputData;

public class GameEvalPresenter implements EvaluatePositionOutputBoundary {
    private GameEvalViewModel viewModel;

    public GameEvalPresenter(GameEvalViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void setEvaluation(EvaluatePositionOutputData outputData) {
        if (outputData.isSuccess()) {
            viewModel.getState().setEval(outputData.getEvaluation());
            viewModel.notifyStateChanged();
        }
    }
}

