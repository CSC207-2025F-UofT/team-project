package entities;

import java.util.ArrayList;
import java.util.List;

public class ChessGame {
    private ArrayList<String> boardStateList;
    private String date;
    private String whiteUser;
    private String blackUser;
    private int whiteRating;
    private int blackRating;

    // Default blank game
    public ChessGame() {
        this.boardStateList = new ArrayList<>(List.of("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"));
        this.date = "1970/01";
        this.whiteUser = "White";
        this.blackUser = "Black";
        this.whiteRating = 0;
        this.blackRating = 0;
    }

    public ChessGame(ArrayList<String> boardStateList,
                     String date,
                     String whiteUser,
                     String blackUser,
                     int whiteRating,
                     int blackRating) {
        this.boardStateList = boardStateList;
        this.date = date;
        this.whiteUser = whiteUser;
        this.blackUser = blackUser;
        this.whiteRating = whiteRating;
        this.blackRating = blackRating;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public ArrayList<String> getBoardStateList() {
        return boardStateList;
    }

    public void setBoardStateList(ArrayList<String> boardStateList) {
        this.boardStateList = boardStateList;
    }

    public String getBlackUser() {
        return blackUser;
    }

    public void setBlackUser(String blackUser) {
        this.blackUser = blackUser;
    }

    public String getWhiteUser() {
        return whiteUser;
    }

    public void setWhiteUser(String whiteUser) {
        this.whiteUser = whiteUser;
    }

    public int getBlackRating() {
        return blackRating;
    }

    public void setBlackRating(int blackRating) {
        this.blackRating = blackRating;
    }

    public int getWhiteRating() {
        return whiteRating;
    }

    public void setWhiteRating(int whiteRating) {
        this.whiteRating = whiteRating;
    }
}
