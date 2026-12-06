package use_case.finish_round;


import entity.NormalScoring;
import entity.Player;
import entity.Round;
import entity.RoundStatus;

/**
 * interactor for the finish round use case
 */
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

        int pointsChange = scoring.pointsFor(round);

        if (round.getStatus() == RoundStatus.WON){
            player.recordWin(pointsChange, round.attemptsUsed());
        } else {
            player.recordLoss(pointsChange);
        }

        boolean saved = true;
        try {
            dataAccess.save(player);
        } catch (RuntimeException exception){
            saved = false;
        }

        boolean won = round.getStatus() == RoundStatus.WON;
        String landmark = round.getTarget().getLandmark();

        FinishRoundOutputData outputData = new FinishRoundOutputData(
                player.getName(),
                pointsChange,
                player.getPoints(),
                won,
                player.getCurrentStreak(),
                saved,
                inputData.getCorrectAnswer(),
                landmark
        );
        presenter.prepareSuccessView(outputData);
    }
}
