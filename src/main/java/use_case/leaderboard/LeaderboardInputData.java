package use_case.leaderboard;

import java.time.LocalDate;

public class LeaderboardInputData {
    private final String cubeType;
    private final LocalDate date;
    private final String username;
    private final int page;

    public LeaderboardInputData(
            String cubeType,
            LocalDate date,
            String username,
            int page
    ) {
        this.cubeType = cubeType;
        this.date = date;
        this.username = username;
        this.page = page;
    }

    public String getCubeType() {
        return cubeType;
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
