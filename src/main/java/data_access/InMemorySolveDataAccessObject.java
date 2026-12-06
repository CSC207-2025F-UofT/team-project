package data_access;

import entity.PuzzleType;
import entity.Solve;
import use_case.load_scramble.LoadScrambleDataAccessInterface;
import use_case.submit_solve.SubmitSolveDataAccessInterface;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Stores solves in memory for the lifetime of the program.
 * (used until we set up the DB)
 */
public class InMemorySolveDataAccessObject
        implements LoadScrambleDataAccessInterface, SubmitSolveDataAccessInterface {

    private final List<Solve> solves = new ArrayList<>();
    private String currentUsername;

    /** Set the logged-in user */
    public void setCurrentUsername(String username) {
        this.currentUsername = username;
    }

    @Override
    public String getCurrentUsername() {
        return currentUsername;
    }

    @Override
    public Solve getSolve(String username, PuzzleType puzzleType, LocalDate date) {
        for (Solve solve : solves) {
            if (solve.getUsername().equals(username)
                    && solve.getScramble().getPuzzleType() == puzzleType
                    && solve.getScramble().getDate().equals(date)) {
                return solve;
            }
        }
        return null;
    }

    @Override
    public void save(Solve solve) {
        solves.add(solve);
    }
}