package interface_adapter.finish_round;

import entity.Player;
import entity.Round;
import use_case.finish_round.FinishRoundInputBoundary;
import use_case.finish_round.FinishRoundInputData;

public class FinishRoundController {
    private final FinishRoundInputBoundary finishRoundUseCaseInteractor;

    public FinishRoundController(FinishRoundInputBoundary finishRoundUseCaseInteractor){
        this.finishRoundUseCaseInteractor = finishRoundUseCaseInteractor;
    }

    public void execute(String username, Round round, String correctAnswer){
        final FinishRoundInputData finishRoundInputData = new FinishRoundInputData(username, round, correctAnswer);
        finishRoundUseCaseInteractor.execute(finishRoundInputData);
    }
}
