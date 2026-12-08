package use_case.submit_solve;

import entity.PuzzleType;
import entity.Scramble;
import entity.Solve;
import use_case.DailyScrambleProvider;

import java.time.Clock;
import java.time.LocalDate;


/**
 * Saves the user's solve of today's scramble for the selected puzzle,
 * as long as they have not already solved it today.
 */
public class SubmitSolveInteractor implements SubmitSolveInputBoundary {
    private final SubmitSolveDataAccessInterface dataAccess;
    private final DailyScrambleProvider scrambleProvider;
    private final SubmitSolveOutputBoundary presenter;
    private final Clock clock;

    public SubmitSolveInteractor(SubmitSolveDataAccessInterface dataAccess,
                                 DailyScrambleProvider scrambleProvider,
                                 SubmitSolveOutputBoundary presenter,
                                 Clock clock) {
        this.dataAccess = dataAccess;
        this.scrambleProvider = scrambleProvider;
        this.presenter = presenter;
        this.clock = clock;
    }


    @Override
    public void execute(SubmitSolveInputData inputData) {
        PuzzleType puzzleType = inputData.getPuzzleType();
        long solveTime = inputData.getSolveTime();
        LocalDate today = LocalDate.now(clock);
        String username = dataAccess.getCurrentUsername();

        if (username == null) {
            presenter.prepareFailView("You must be logged in to submit a solve.");
            return;
        }

        if (solveTime <= 0) {
            presenter.prepareFailView("Invalid solve time");
            return;
        }

        if (dataAccess.getSolve(username, puzzleType, today) != null) {
            presenter.prepareFailView("You have already solved today's scramble.");
            return;
        }

        // use provider to get the scramble, not current view
        Scramble scramble;
        try {
            scramble = scrambleProvider.getDailyScramble(puzzleType, today);
        } catch (RuntimeException e) {
            presenter.prepareFailView("Could not save your solve. Please try again.");
            return;
        }

        Solve solve = new Solve(username, scramble, solveTime);
        dataAccess.save(solve);
        presenter.prepareSuccessView(new SubmitSolveOutputData(puzzleType, solveTime));

    }
}
