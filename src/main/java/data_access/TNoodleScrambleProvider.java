package data_access;

import entity.PuzzleType;
import entity.Scramble;
import use_case.DailyScrambleProvider;

import java.time.LocalDate;

public class TNoodleScrambleProvider implements DailyScrambleProvider {


    @Override
    public Scramble getDailyScramble(PuzzleType puzzleType, LocalDate date) {
        return null;
    }
}
