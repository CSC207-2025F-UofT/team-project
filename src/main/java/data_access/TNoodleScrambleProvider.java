package data_access;

import entity.PuzzleType;
import entity.Scramble;
import org.worldcubeassociation.tnoodle.scrambles.PuzzleRegistry;
import use_case.DailyScrambleProvider;

import java.time.LocalDate;

/**
 * Generates official WCA random-state scrambles with TNoodle (the WCA's scramble program).
 */
public class TNoodleScrambleProvider implements DailyScrambleProvider {

    @Override
    public Scramble getDailyScramble(PuzzleType puzzleType, LocalDate date) {
        String moves = toTNoodlePuzzle(puzzleType).getScrambler().generateScramble();
        return new Scramble(puzzleType, date, moves);
    }

    /** Mapping to the defined puzzle types */
    static PuzzleRegistry toTNoodlePuzzle(PuzzleType puzzleType) {
        switch (puzzleType) {
            case TWO:
                return PuzzleRegistry.TWO;
            case THREE:
                return PuzzleRegistry.THREE;
            case FOUR:
                return PuzzleRegistry.FOUR;
            case FIVE:
                return PuzzleRegistry.FIVE;
            case SIX:
                return PuzzleRegistry.SIX;
            case SEVEN:
                return PuzzleRegistry.SEVEN;
            case SKEWB:
                return PuzzleRegistry.SKEWB;
            case MEGAMINX:
                return PuzzleRegistry.MEGA;
            case PYRAMINX:
                return PuzzleRegistry.PYRA;
            case SQUARE_1:
                return PuzzleRegistry.SQ1;
            default:
                throw new IllegalArgumentException("No TNoodle puzzle for " + puzzleType);
        }
    }
}