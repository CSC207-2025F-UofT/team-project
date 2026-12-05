package use_case.log_input;

import entity.Board;
import entity.GuessRecord;
import entity.RoundRecord;
import entity.Team;

import java.util.ArrayList;

/**
 * Log Input Interactor: records a guess into the current round's history.
 */
public class LogInputInteractor implements LogInputInputBoundary {
    private final LogInputDataAccessInterface logInputDataAccess;
    private final LogInputOutputBoundary logInputPresenter;

    /**
     * Creates the Log Input Interactor.
     * @param logInputDataAccess the data access object that stores the rounds
     * @param logInputPresenter the presenter to send the result to
     */
    public LogInputInteractor(LogInputDataAccessInterface logInputDataAccess, LogInputOutputBoundary logInputPresenter) {
        this.logInputDataAccess = logInputDataAccess;
        this.logInputPresenter = logInputPresenter;
    }

    /**
     * Logs a guess into the current round. Starts a new round first if there isn't one yet,
     * or if the question has changed since the last guess.
     * @param logInputInputData the guess to log
     */
    @Override
    public void execute(LogInputInputData logInputInputData) {
        final String teamName = logInputInputData.getTeamName();
        final String question = logInputInputData.getQuestionText();

        if (teamName == null || question == null) {
            logInputPresenter.prepareFailView("TeamName or Question text is null");
            return;
        }

        RoundRecord roundRecord = logInputDataAccess.getCurrentRoundRecord();

        // A new question has to start a new round. I think this is the best place to do it.
        if (roundRecord == null || !roundRecord.getQuestionText().equals(question)) {
            final int roundNumber;
            if (roundRecord != null) {
                roundNumber = roundRecord.getRoundNumber() + 1;
            }
            else {
                roundNumber = 1;
            }
            roundRecord = new RoundRecord(roundNumber, question, new ArrayList<>());
            logInputDataAccess.setCurrentRoundRecord(roundRecord);
        }

        final String guess = logInputInputData.getGuess();
        final boolean correct = logInputInputData.isCorrect();
        final int points = logInputInputData.getPointsAwarded();

        GuessRecord guessRecord = new GuessRecord(teamName, question, guess, correct, points);
        roundRecord.addGuess(guessRecord);

        Board board = logInputDataAccess.getCurrentBoard();
        Team team1 = board.getTeam1();
        Team team2 = board.getTeam2();
        String currentWinner = "";
        String currentLoser = "";

        if (team1.getScore() > team2.getScore()) {
            currentWinner = team1.getName();
            currentLoser = team2.getName();
        }
        else if (team1.getScore() < team2.getScore()) {
            currentWinner = team2.getName();
            currentLoser = team1.getName();
        }
        else {
            currentWinner = "";
            currentLoser = "";
        }

        LogInputOutputData logInputOutputData = new LogInputOutputData(roundRecord.getRoundNumber(), teamName, question, guess, points, correct, currentWinner, currentLoser);
        logInputPresenter.prepareSuccessView(logInputOutputData);
    }
}
