package use_case.load_friends;

import entity.PuzzleType;

public class LoadFriendsInputData {
    private final PuzzleType puzzleType;

    public LoadFriendsInputData(PuzzleType puzzleType) {
        this.puzzleType = puzzleType;
    }

    public PuzzleType getPuzzleType() {
        return puzzleType;
    }
}