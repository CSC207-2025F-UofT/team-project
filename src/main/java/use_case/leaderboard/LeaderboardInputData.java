package use_case.leaderboard;

import entity.PuzzleType;
import java.time.LocalDate;

public class LeaderboardInputData {
    private final PuzzleType puzzleType;
    private final LocalDate date;
    private final String username;
    private final int page;

    public LeaderboardInputData(
            PuzzleType puzzleType, LocalDate date, String username, int page
    ) {
        this.puzzleType = puzzleType;
        this.date = date;
        this.username = username;
        this.page = page;
    }

    public PuzzleType getPuzzleType() {
        return puzzleType;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getUsername() {
        return username;
    }

    public int getPage() {
        return page;
    }
}