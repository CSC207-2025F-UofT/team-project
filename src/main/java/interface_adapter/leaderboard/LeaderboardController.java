package interface_adapter.leaderboard;

import use_case.leaderboard.LeaderboardInputBoundary;
import use_case.leaderboard.LeaderboardInputData;
import entity.PuzzleType;
import java.time.LocalDate;

public class LeaderboardController {
    private final LeaderboardInputBoundary interactor;

    public LeaderboardController(LeaderboardInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(PuzzleType puzzleType, LocalDate date, String username, int page) {
        LeaderboardInputData inputData =
                new LeaderboardInputData(puzzleType, date, username, page);
        interactor.execute(inputData);
    }
}
