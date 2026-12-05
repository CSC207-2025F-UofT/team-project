package use_case.load_scramble;

import entity.PuzzleType;

/** Input for loading the daily scramble: which puzzle the user selected. */
public class LoadScrambleInputData {
    private final PuzzleType puzzleType;

    public LoadScrambleInputData(PuzzleType puzzleType) {
        this.puzzleType = puzzleType;
    }

    public PuzzleType getPuzzleType() {
        return puzzleType;
    }
}
