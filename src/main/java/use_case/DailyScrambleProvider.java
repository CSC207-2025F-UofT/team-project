package use_case;

import entity.PuzzleType;
import entity.Scramble;

import java.time.LocalDate;

/** Supplies the scramble that every user gets for a given puzzle on a given day. */
public interface DailyScrambleProvider {

    Scramble getDailyScramble(PuzzleType puzzleType, LocalDate date);

}
