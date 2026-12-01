package data_access;

import entity.PuzzleType;
import entity.Solve;
import use_case.load_scramble.LoadScrambleDataAccessInterface;
import use_case.submit_solve.SubmitSolveDataAccessInterface;

import java.time.LocalDate;

public class InMemorySolveDataAccessObject implements LoadScrambleDataAccessInterface, SubmitSolveDataAccessInterface {
    @Override
    public String getCurrentUsername() {
        return "";
    }

    @Override
    public Solve getSolve(String username, PuzzleType puzzleType, LocalDate date) {
        return null;
    }

    @Override
    public void save(Solve solve) {

    }
}
