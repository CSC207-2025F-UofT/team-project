package use_case.submit_solve;

import entity.PuzzleType;

/** Output of a successful solve submission, passed to the presenter. */
public class SubmitSolveOutputData {

    private final PuzzleType puzzleType;
    private final long solveTime;

    public SubmitSolveOutputData(PuzzleType puzzleType, long solveTime) {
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
