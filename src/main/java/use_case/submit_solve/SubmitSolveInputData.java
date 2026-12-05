package use_case.submit_solve;

import entity.PuzzleType;

/** Input for submitting a Solve: which puzzle was solved and how long it took. */
public class SubmitSolveInputData {

    private final PuzzleType puzzleType;
    private final long solveTime;

    public SubmitSolveInputData(PuzzleType puzzleType, long solveTime) {
        this.puzzleType = puzzleType;
        this.solveTime = solveTime;
    }

    public PuzzleType getPuzzleType() {
        return puzzleType;
    }

    public long getSolveTime() {
        return solveTime;
    }


}
