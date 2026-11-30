package interface_adapter.leaderboard;

import use_case.leaderboard.LeaderboardInputBoundary;
import use_case.leaderboard.LeaderboardInputData;

import java.time.LocalDate;

public class LeaderboardController {
    private final LeaderboardInputBoundary interactor;

    public LeaderboardController(LeaderboardInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String cubeType, LocalDate date, String username, int page) {
        LeaderboardInputData inputData =
                new LeaderboardInputData(cubeType, date, username, page);
        interactor.execute(inputData);
    }
}
