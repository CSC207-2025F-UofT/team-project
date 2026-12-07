package data_access;

import entity.PuzzleType;
import entity.Scramble;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TNoodleScrambleProviderTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 5);

    private final TNoodleScrambleProvider provider = new TNoodleScrambleProvider();

    /** Runs once for each of the 10 puzzle types. */
    @ParameterizedTest
    @EnumSource(PuzzleType.class)
    void generatesScrambleForEveryPuzzleType(PuzzleType puzzleType) {
        Scramble scramble = provider.getDailyScramble(puzzleType, DATE);

        assertNotNull(scramble);
        assertEquals(puzzleType, scramble.getPuzzleType());
        assertEquals(DATE, scramble.getDate());
        assertNotNull(scramble.getMoves());
        assertFalse(scramble.getMoves().isBlank());
    }

    @Test
    void everyPuzzleTypeHasATNoodlePuzzle() {
        for (PuzzleType puzzleType : PuzzleType.values()) {
            assertNotNull(TNoodleScrambleProvider.toTNoodlePuzzle(puzzleType), puzzleType.name());
        }
    }
}