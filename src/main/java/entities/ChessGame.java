package entities;

import java.util.ArrayList;
import java.util.List;

//represents a chess game,
public class ChessGame {
    private ArrayList<String> boardStateList;
    private String date;
    private String whiteUser;
    private String blackUser;
    private int whiteRating;
    private int blackRating;

    //constructs a default blank chess game
    public ChessGame() {
        this.boardStateList = new ArrayList<>(List.of("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"));
        this.date = "1970/01";
        this.whiteUser = "White";
        this.blackUser = "Black";
        this.whiteRating = 0;
        this.blackRating = 0;
    }

    //constructs a chess game with the specified board states and metadata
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

    //returns the date of the chess game
    public String getDate() {
        return date;
    }

    //sets the date of the chess game
    public void setDate(String date) {
        this.date = date;
    }

    //returns the list of board states for this game
    public ArrayList<String> getBoardStateList() {
        return boardStateList;
    }

    //sets the list of board states for this game
    public void setBoardStateList(ArrayList<String> boardStateList) {
        this.boardStateList = boardStateList;
    }

    //returns the user of the player controlling black pieces
    public String getBlackUser() {
        return blackUser;
    }

    //sets the user of the player controlling black pieces
    public void setBlackUser(String blackUser) {
        this.blackUser = blackUser;
    }

    //returns the user of the player controlling white pieces
    public String getWhiteUser() {
        return whiteUser;
    }

    //sets the user of the player controlling white pieces
    public void setWhiteUser(String whiteUser) {
        this.whiteUser = whiteUser;
    }

    //returns the rating of the black player
    public int getBlackRating() {
        return blackRating;
    }

    //sets the rating of the black player
    public void setBlackRating(int blackRating) {
        this.blackRating = blackRating;
    }

    //returns the rating of the white player
    public int getWhiteRating() {
        return whiteRating;
    }

    //sets the rating of the white player
    public void setWhiteRating(int whiteRating) {
        this.whiteRating = whiteRating;
    }
}
