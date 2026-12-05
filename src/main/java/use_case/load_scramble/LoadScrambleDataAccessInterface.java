package use_case.load_scramble;

import entity.PuzzleType;
import entity.Solve;

import java.time.LocalDate;

/** To retrieve relevant data from storage for this use case */
public interface LoadScrambleDataAccessInterface {
    /** @return the logged-in user's username, or null if nobody is logged in */
    String getCurrentUsername();

    /** @return the user's solve for that puzzle on that date, or null if there is none */
    Solve getSolve(String username, PuzzleType puzzleType, LocalDate date);
}