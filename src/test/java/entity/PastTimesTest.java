package entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PastTimesTest {
    private static final LocalDate DAY = LocalDate.of(2026, 11, 30);

    private static Solve solve(PuzzleType puzzleType, LocalDate date, long solveTime) {
        return new Solve("jae", new Scramble(puzzleType, date, "R U"), solveTime);
    }

    @Test
    void solvesAreSortedOldestFirst() {
        PastTimes pastTimes = new PastTimes(List.of(
                solve(PuzzleType.THREE, DAY, 1),
                solve(PuzzleType.THREE, DAY.minusDays(2), 2),
                solve(PuzzleType.THREE, DAY.minusDays(1), 3)));

        List<Solve> solves = pastTimes.getSolves();
        assertEquals(DAY.minusDays(2), solves.get(0).getScramble().getDate());
        assertEquals(DAY.minusDays(1), solves.get(1).getScramble().getDate());
        assertEquals(DAY, solves.get(2).getScramble().getDate());
    }

    @Test
    void filter_keepsMatchingTypeOnOrAfterStartDate() {
        PastTimes pastTimes = new PastTimes(List.of(
                solve(PuzzleType.THREE, DAY.minusDays(3), 1),
                solve(PuzzleType.THREE, DAY.minusDays(2), 2),
                solve(PuzzleType.TWO, DAY, 3),
                solve(PuzzleType.THREE, DAY, 4)));

        List<Solve> filtered = pastTimes.filter(PuzzleType.THREE, DAY.minusDays(2)).getSolves();

        assertEquals(2, filtered.size());
        assertEquals(2, filtered.get(0).getSolveTime());
        assertEquals(4, filtered.get(1).getSolveTime());
    }

    @Test
    void filter_nullStartDateKeepsEveryDate() {
        PastTimes pastTimes = new PastTimes(List.of(
                solve(PuzzleType.THREE, DAY.minusDays(1000), 1),
                solve(PuzzleType.THREE, DAY, 2)));

        assertEquals(2, pastTimes.filter(PuzzleType.THREE, null).getSolves().size());
    }

    @Test
    void solvesCannotBeModified() {
        PastTimes pastTimes = new PastTimes(List.of(solve(PuzzleType.THREE, DAY, 1)));

        assertThrows(UnsupportedOperationException.class,
                () -> pastTimes.getSolves().add(solve(PuzzleType.THREE, DAY, 2)));
    }
}
