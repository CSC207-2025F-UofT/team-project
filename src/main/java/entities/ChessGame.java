package entities;

import java.util.ArrayList;
import java.util.List;

/**
 * represents a chess game
 */

public class ChessGame {
    private ArrayList<String> boardStateList;
    private String date;
    private String whiteUser;
    private String blackUser;
    private int whiteRating;
    private int blackRating;

    /**
     * constructs a default blank chess game
     */
    public ChessGame() {
        this.boardStateList = new ArrayList<>(List.of("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"));
        this.date = "1970/01";
        this.whiteUser = "White";
        this.blackUser = "Black";
        this.whiteRating = 0;
        this.blackRating = 0;
    }

    /**
     * constructs a chess game with the specified board states and metadata
     * @param boardStateList list of board states
     * @param date date of the game
     * @param whiteUser username of the white player
     * @param blackUser username of the black player
     * @param whiteRating rating of the white player
     * @param blackRating rating of the black player
     */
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

    /**
     * returns the date of the chess game
     * @return the date of the chess game
     */
    public String getDate() {
        return date;
    }

    /**
     * sets the date of the chess game
     * @param date the date of game sets
     */
    public void setDate(String date) {
        this.date = date;
    }

    /**
     * returns the list of board states for this game
     * @return the list of board states for this game
     */
    public ArrayList<String> getBoardStateList() {
        return boardStateList;
    }

    /**
     * sets the list of board states for this game
     * @param boardStateList the list of FEN Strings sets
     */
    public void setBoardStateList(ArrayList<String> boardStateList) {
        this.boardStateList = boardStateList;
    }

    /**
     * returns the username of the player controlling black pieces
     * @return the username of the black player
     */
    public String getBlackUser() {
        return blackUser;
    }

    /**
     * sets the user of the player controlling black pieces
     * @param blackUser the black player's username to set
     */
    public void setBlackUser(String blackUser) {
        this.blackUser = blackUser;
    }

    /**
     * returns the user of the player controlling white pieces
     * @return the white player's username
     */
    public String getWhiteUser() {
        return whiteUser;
    }

    /**
     * sets the user of the player controlling white pieces
     * @param whiteUser the white player's name to set
     */
    public void setWhiteUser(String whiteUser) {
        this.whiteUser = whiteUser;
    }

    /**
     * returns the rating of the black player
     * @return the rating of the black player
     */
    public int getBlackRating() {
        return blackRating;
    }

    /**
     * sets the rating of the black player
     * @param blackRating the rating of the black player to set
     */
    public void setBlackRating(int blackRating) {
        this.blackRating = blackRating;
    }

    /**
     * returns the rating of the white player
     * @return the rating of the white player
     */
    public int getWhiteRating() {
        return whiteRating;
    }

    /**
     * sets the rating of the white player
     * @param whiteRating the rating of the white player to set
     */
    public void setWhiteRating(int whiteRating) {
        this.whiteRating = whiteRating;
    }
}
