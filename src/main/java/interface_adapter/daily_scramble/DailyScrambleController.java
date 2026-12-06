package interface_adapter.daily_scramble;

import entity.PuzzleType;
import use_case.load_scramble.LoadScrambleInputBoundary;
import use_case.load_scramble.LoadScrambleInputData;
import use_case.submit_solve.SubmitSolveInputBoundary;
import use_case.submit_solve.SubmitSolveInputData;

/** Turns user actions in the Daily Scramble view into calls to the use cases. */
public class DailyScrambleController {
    private final LoadScrambleInputBoundary loadScrambleInteractor;
    private final SubmitSolveInputBoundary submitSolveInteractor;

    public DailyScrambleController(LoadScrambleInputBoundary loadScrambleInteractor,
                                   SubmitSolveInputBoundary submitSolveInteractor) {
        this.loadScrambleInteractor = loadScrambleInteractor;
        this.submitSolveInteractor = submitSolveInteractor;
    }

    public void selectPuzzle(PuzzleType puzzleType) {
        loadScrambleInteractor.execute(new LoadScrambleInputData(puzzleType));
    }

    public void submitSolve(PuzzleType puzzleType, long solveTimeMillis) {
        submitSolveInteractor.execute(new SubmitSolveInputData(puzzleType, solveTimeMillis));
    }

    public void switchToDailyScrambleView() {
        loadScrambleInteractor.switchToDailyScrambleView();
    }

    public void switchToLoggedInView() {
        loadScrambleInteractor.switchToLoggedInView();
    }

}
