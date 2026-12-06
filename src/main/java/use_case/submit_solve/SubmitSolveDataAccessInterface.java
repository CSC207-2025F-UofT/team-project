package use_case.submit_solve;

import entity.PuzzleType;
import entity.Solve;

import java.time.LocalDate;

/** Data the submit-solve use case needs from storage. */
public interface SubmitSolveDataAccessInterface {
    /** @return the logged-in user's username, or null if nobody is logged in */
    String getCurrentUsername();

    /** @return the user's solve for that puzzle on that date, or null if there is none */
    Solve getSolve(String username, PuzzleType puzzleType, LocalDate date);

    void save(Solve solve);
}