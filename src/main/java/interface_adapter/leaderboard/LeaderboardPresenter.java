package interface_adapter.leaderboard;

import use_case.leaderboard.LeaderboardOutputBoundary;
import use_case.leaderboard.LeaderboardOutputData;

public class LeaderboardPresenter implements LeaderboardOutputBoundary {
    private final LeaderboardState state;

    public LeaderboardPresenter(LeaderboardState state) {
        this.state = state;
    }

    @Override
    public void present(LeaderboardOutputData outputData) {
        state.setSolves(outputData.getSolves());
        state.setUserRank(outputData.getUserRank());
        state.setHasMore(outputData.hasMore());
    }
}