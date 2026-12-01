package data_access;

import entity.PuzzleType;
import entity.Solve;
import use_case.load_scramble.LoadScrambleDataAccessInterface;
import use_case.submit_solve.SubmitSolveDataAccessInterface;
import use_case.leaderboard.LeaderboardDataAccessInterface;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InMemorySolveDataAccessObject implements
        LoadScrambleDataAccessInterface,
        SubmitSolveDataAccessInterface,
        LeaderboardDataAccessInterface {

    private final List<Solve> solves = new ArrayList<>();

    @Override
    public List<Solve> getSolvesForLeaderboard(PuzzleType puzzleType, LocalDate date) {
        List<Solve> matchingSolves = new ArrayList<>();

        for (Solve solve : solves) {
            if (solve.getScramble().getPuzzleType() == puzzleType
                    && solve.getScramble().getDate().equals(date)) {
                matchingSolves.add(solve);
            }
        }

        return matchingSolves;
    }

    public void saveSolve(Solve solve) {
        solves.add(solve);
    }
}