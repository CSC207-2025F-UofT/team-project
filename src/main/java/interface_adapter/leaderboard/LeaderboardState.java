package interface_adapter.leaderboard;

import entity.Solve;
import java.util.List;

public class LeaderboardState {
    private List<Solve> solves;
    private Integer userRank;
    private boolean hasMore;

    public List<Solve> getSolves() {
        return solves;
    }

    public void setSolves(List<Solve> solves) {
        this.solves = solves;
    }

    public Integer getUserRank() {
        return userRank;
    }

    public void setUserRank(Integer userRank) {
        this.userRank = userRank;
    }

    public boolean hasMore() {
        return hasMore;
    }

    public void setHasMore(boolean hasMore) {
        this.hasMore = hasMore;
    }
}