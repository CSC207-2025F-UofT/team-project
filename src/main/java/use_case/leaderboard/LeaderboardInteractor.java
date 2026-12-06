package use_case.leaderboard;

import entity.Solve;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class LeaderboardInteractor implements LeaderboardInputBoundary {
    private final LeaderboardDataAccessInterface dataAccess;
    private final LeaderboardOutputBoundary presenter;

    public LeaderboardInteractor(
            LeaderboardDataAccessInterface dataAccess,
            LeaderboardOutputBoundary presenter
    ) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(LeaderboardInputData inputData) {
        List<Solve> allSolves = new ArrayList<>(
                dataAccess.getSolvesForLeaderboard(
                        inputData.getPuzzleType(),
                        inputData.getDate()
                )
        );

        allSolves.sort(Comparator.comparingLong(Solve::getSolveTime));

        Integer userRank = null;
        for (int i = 0; i < allSolves.size(); i++) {
            if (allSolves.get(i).getUsername().equals(inputData.getUsername())) {
                userRank = i + 1;
                break;
            }
        }

        int page = Math.max(inputData.getPage(), 0);
        int start = Math.min(page * 10, allSolves.size());
        int end = Math.min(start + 10, allSolves.size());

        List<Solve> pageSolves = new ArrayList<>(allSolves.subList(start, end));
        boolean hasMore = end < allSolves.size();

        presenter.present(new LeaderboardOutputData(pageSolves, userRank, hasMore));
    }
}