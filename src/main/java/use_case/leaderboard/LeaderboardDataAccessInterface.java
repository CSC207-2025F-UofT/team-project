package use_case.leaderboard;

import entity.PuzzleType;
import entity.Solve;
import java.time.LocalDate;
import java.util.List;

public interface LeaderboardDataAccessInterface {
    List<Solve> getSolvesForLeaderboard(PuzzleType puzzleType, LocalDate date);
}