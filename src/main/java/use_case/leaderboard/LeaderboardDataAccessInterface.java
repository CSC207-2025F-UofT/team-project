package use_case.leaderboard;

import entity.Solve;
import java.time.LocalDate;
import java.util.List;

public interface LeaderboardDataAccessInterface {
    List<Solve> getSolvesForLeaderboard(String cubeType, LocalDate date);
}
