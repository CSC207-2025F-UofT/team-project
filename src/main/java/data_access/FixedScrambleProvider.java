package data_access;

import entity.PuzzleType;
import entity.Scramble;
import use_case.DailyScrambleProvider;

import java.time.LocalDate;

/**
 * Returns a fixed placeholder (until TNoodleScrambleProvider is implemented)
 * scramble for every puzzle and date. Replace with TNoodleScrambleProvider in AppBuilder.
 */
public class FixedScrambleProvider implements DailyScrambleProvider {

    @Override
    public Scramble getDailyScramble(PuzzleType puzzleType, LocalDate date) {
        String moves = "R U R' U' F2 D L2 B' (placeholder " + puzzleType.getDisplayName() + " scramble)";
        return new Scramble(puzzleType, date, moves);
    }
}