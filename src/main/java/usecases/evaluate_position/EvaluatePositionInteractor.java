package usecases.evaluate_position;

import entities.ComputerEval;
import usecases.api_interfaces.IComputerEvaluation;

public class EvaluatePositionInteractor implements EvaluatePositionInputBoundary{
    private final EvaluatePositionOutputBoundary presenter;
    private final IComputerEvaluation computer;

    public EvaluatePositionInteractor(EvaluatePositionOutputBoundary presenter,
                                      IComputerEvaluation computer) {
        this.presenter = presenter;
        this.computer = computer;
    }

    @Override
    public void execute(String FEN) {
        try {
            ComputerEval eval = computer.getEvaluation(FEN, 12);
            presenter.setEvaluation(new EvaluatePositionOutputData(eval.getEvaluation(), true));
        } catch (Exception e){
            presenter.setEvaluation(new EvaluatePositionOutputData(0, false));
        }
    }
}
