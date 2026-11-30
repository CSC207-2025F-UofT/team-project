package use_case.leaderboard;

import entity.Solve;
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
        List<Solve> solves = dataAccess.getSolvesForLeaderboard(
                inputData.getCubeType(),
                inputData.getDate()
        );

        LeaderboardOutputData outputData =
                new LeaderboardOutputData(solves, null, false);

        presenter.present(outputData);
    }
}
