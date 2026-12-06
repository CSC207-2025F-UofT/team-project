package use_case.load_scramble;

import entity.PuzzleType;

/** Output of loading the daily scramble, passed to the presenter. */
public class LoadScrambleOutputData {

    /** Value of previousSolveTime when the user has not solved this puzzle today. */
    public static final long NO_PREVIOUS_TIME = -1;

    private final PuzzleType puzzleType;
    private final String scrambleText;
    private final long previousSolveTime;

    public LoadScrambleOutputData(PuzzleType puzzleType, String scrambleText, long previousSolveTime) {
        this.puzzleType = puzzleType;
        this.scrambleText = scrambleText;
        this.previousSolveTime = previousSolveTime;
    }

    public PuzzleType getPuzzleType() {
        return puzzleType;
    }

    public String getScrambleText() {
        return scrambleText;
    }

    public long getPreviousSolveTime() {
        return previousSolveTime;
    }

}
