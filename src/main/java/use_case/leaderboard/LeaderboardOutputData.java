package use_case.leaderboard;

import entity.Solve;
import java.util.List;

public class LeaderboardOutputData {
    private final List<Solve> solves;
    private final Integer userRank;
    private final boolean hasMore;

    public LeaderboardOutputData(List<Solve> solves, Integer userRank, boolean hasMore) {
        this.solves = solves;
        this.userRank = userRank;
        this.hasMore = hasMore;
    }

    public List<Solve> getSolves() {
        return solves;
    }

    public Integer getUserRank() {
        return userRank;
    }

    public boolean hasMore() {
        return hasMore;
    }
}
