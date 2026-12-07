package entity;

import java.io.Serializable;
import java.time.LocalDateTime;

public record GameResult(String player1Name, String player2Name, int player1Score, int player2Score,
                         String winnerName, LocalDateTime endedAt) implements Serializable {
    private static final long serialVersionUID = 1L;

    public String getPlayer1Name() { return player1Name; }
    public String getPlayer2Name() { return player2Name; }
    public int getPlayer1Score() { return player1Score; }
    public int getPlayer2Score() { return player2Score; }
    public String getWinnerName() { return winnerName; }
    public LocalDateTime getEndedAt() { return endedAt; }
    public boolean isDraw() { return winnerName == null; }
}