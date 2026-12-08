package use_case.load_scramble;

import entity.PuzzleType;
import entity.Scramble;
import entity.Solve;
import use_case.DailyScrambleProvider;

import java.time.Clock;
import java.time.LocalDate;


/**
 * Loads the daily scramble for the selected puzzle, unless the user has
 * already solved that puzzle today, in which case their time is shown instead.
 */
public class LoadScrambleInteractor implements LoadScrambleInputBoundary {

    private final LoadScrambleDataAccessInterface dataAccess;
    private final DailyScrambleProvider scrambleProvider;
    private final LoadScrambleOutputBoundary presenter;
    private final Clock clock;

    public LoadScrambleInteractor(LoadScrambleDataAccessInterface dataAccess,
                                  DailyScrambleProvider scrambleProvider,
                                  LoadScrambleOutputBoundary presenter,
                                  Clock clock) {
        this.dataAccess = dataAccess;
        this.scrambleProvider = scrambleProvider;
        this.presenter = presenter;
        this.clock = clock;
    }


    @Override
    public void execute(LoadScrambleInputData inputData) {

        PuzzleType puzzleType = inputData.getPuzzleType();
        LocalDate today = LocalDate.now(clock);
        String username = dataAccess.getCurrentUsername();

        if (username == null) {
            presenter.prepareFailView("You must be logged in to solve the daily scramble.");
            return;
        }

        Solve existing = dataAccess.getSolve(username, puzzleType, today);
        if (existing != null) {
            presenter.prepareAlreadySolvedView(new LoadScrambleOutputData(
                    puzzleType, existing.getScramble().getMoves(), existing.getSolveTime()));
            return;
        }

        Scramble scramble;
        try {
            scramble = scrambleProvider.getDailyScramble(puzzleType, today);
        } catch (RuntimeException e) {
            presenter.prepareFailView("Could not load today's scramble. Please try again.");
            return;
        }

        presenter.prepareScrambleView(new LoadScrambleOutputData(
                puzzleType, scramble.getMoves(), LoadScrambleOutputData.NO_PREVIOUS_TIME));

    }

    @Override
    public void switchToDailyScrambleView() {
        presenter.switchToDailyScrambleView();
    }

    @Override
    public void switchToLoggedInView() {
        presenter.switchToLoggedInView();
    }

}
