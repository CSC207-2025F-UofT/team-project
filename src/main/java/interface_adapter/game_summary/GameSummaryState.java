package interface_adapter.game_summary;

import java.util.ArrayList;
import java.util.List;

/**
 * The state information shown on the Game Summary screen.
 */
public class GameSummaryState {
    private String teamWon = "";
    private String teamLost = "";
    private int questionCount = 0;
    // Each row is one guess: round, question, team, guess, correct, points
    private List<String[]> rows = new ArrayList<>();

    /**
     * Gets every logged guess, in the order they were played.
     * @return the list of rows, each one {round, question, team, guess, correct, points}
     */
    public List<String[]> getRows() {
        return rows;
    }

    /**
     * Replaces all the rows at once.
     * @param rows the new list of rows, each one {round, question, team, guess, correct, points}
     */
    public void setRows(List<String[]> rows) {
        this.rows = rows;
    }

    /**
     * Adds one logged guess to the end of the summary.
     * @param row the guess as {round, question, team, guess, correct, points}
     */
    public void addRow(String[] row) {
        this.rows.add(row);
    }

    public String getTeamWon() {
        return teamWon;
    }
    public void setTeamWon(String teamWon) {
        this.teamWon = teamWon;
    }
    public String getTeamLost() {
        return teamLost;
    }
    public void setTeamLost(String teamLost) {
        this.teamLost = teamLost;
    }
    public int getQuestionCount() {
        return questionCount;
    }
    public void setQuestionCount(int questionCount) {
        this.questionCount = questionCount;
    }
}
