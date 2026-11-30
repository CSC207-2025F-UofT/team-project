package use_case.finish_round;


import entity.NormalScoring;
import entity.Player;
import entity.Round;
import entity.RoundStatus;

public class FinishRoundInteractor implements FinishRoundInputBoundary{
    private final FinishRoundOutputBoundary presenter;
    private final FinishRoundDataAccessInterface dataAccess;
    private final NormalScoring scoring = new NormalScoring();

    public FinishRoundInteractor(FinishRoundDataAccessInterface dataAccess,
                                 FinishRoundOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(FinishRoundInputData inputData) {
        Round round = inputData.getRound();

        if (round == null || !round.isOver()) {
            throw new IllegalArgumentException("Round must be finished");
        }

        Player player = dataAccess.get(inputData.getUsername());
        if (player == null) {
            throw new IllegalArgumentException("Player not found");
        }

        // TODO: calculate points using NormalScoring entity
        int pointsChange = scoring.pointsFor(round);

        // TODO: update Player entity
        if (round.getStatus() == RoundStatus.WON){
            player.recordWin(pointsChange, round.attemptsUsed());
        } else {
            player.recordLoss(pointsChange);
        }

        // TODO: save results -> DAO
        boolean saved = true;
        try {
            dataAccess.savePlayer(player);
        } catch (RuntimeException exception){
            saved = false;
        }

        // TODO: output data -> presenter
        FinishRoundOutputData outputData = new FinishRoundOutputData(player.getName(),
                pointsChange, player.getPoints(), round.getStatus() == RoundStatus.WON,
                player.getCurrentStreak(), saved);
        presenter.prepareSuccessView(outputData);
    }
}
