package interface_adapters.player_cards;

import interface_adapters.DefaultViewstate;

import java.awt.*;

public class PlayerCardsState extends DefaultViewstate {
    private String userPlayerPfp = "";
    private String opponentPlayerPfp = "";
    private String userName = "No game loaded";
    private String opponentName = "No game loaded";
    private int userElo = 0;
    private int opponentElo = 0;
    private int size = 60;
    private Color background = new Color(72, 80, 84);

    public PlayerCardsState(String userPlayerPfp, String opponentPlayerPfp, String userName, String opponentName,
                            int userElo, int opponentElo, int size, Color background) {
        this.userPlayerPfp = userPlayerPfp;
        this.opponentPlayerPfp = opponentPlayerPfp;
        this.userName = userName;
        this.opponentName = opponentName;
        this.userElo = userElo;
        this.opponentElo = opponentElo;
        this.size = size;
        this.background = background;
    }

    /**
     * Creates an empty state, used before any game is loaded.
     */
    public PlayerCardsState() {

    }

    /**
     * Changes every value from another state into this one.
     * @param state the state to copy from
     */
    public void setState(PlayerCardsState state) {
        this.userPlayerPfp = state.getUserPlayerPfp();
        this.opponentPlayerPfp = state.getOpponentPlayerPfp();
        this.userName = state.getUserName();
        this.opponentName = state.getOpponentName();
        this.userElo = state.getUserElo();
        this.opponentElo = state.getOpponentElo();
        this.size = state.getSize();
        this.background = state.getBackground();
    }

    /**
     * Returns the user's profile picture URL.
     * @return the user's profile picture URL
     */
    public String getUserPlayerPfp() {
        return userPlayerPfp;
    }

    /**
     * Sets the user's profile picture URL.
     * @param userPlayerPfp the user's profile picture URL
     */
    public void setUserPlayerPfp(String userPlayerPfp) {
        this.userPlayerPfp = userPlayerPfp;
    }

    /**
     * Returns the opponent's profile picture URL.
     * @return the opponent's profile picture URL
     */
    public String getOpponentPlayerPfp() {
        return opponentPlayerPfp;
    }

    /**
     * Sets the opponent's profile picture URL.
     * @param opponentPlayerPfp the opponent's profile picture URL
     */
    public void setOpponentPlayerPfp(String opponentPlayerPfp) {
        this.opponentPlayerPfp = opponentPlayerPfp;
    }

    /**
     * Returns the user's username.
     * @return the user's username
     */
    public String getUserName() {
        return userName;
    }

    /**
     * Sets the user's username.
     * @param userName the user's username
     */
    public void setUserName(String userName) {
        this.userName = userName;
    }

    /**
     * Returns the opponent's username.
     * @return the opponent's username
     */
    public String getOpponentName() {
        return opponentName;
    }

    /**
     * Sets the opponent's username.
     * @param opponentName the opponent's username
     */
    public void setOpponentName(String opponentName) {
        this.opponentName = opponentName;
    }

    /**
     * Returns the user's rating.
     * @return the user's rating
     */
    public int getUserElo() {
        return userElo;
    }

    /**
     * Sets the user's rating.
     * @param userElo the user's rating
     */
    public void setUserElo(int userElo) {
        this.userElo = userElo;
    }

    /**
     * Returns the opponent's rating.
     * @return the opponent's rating
     */
    public int getOpponentElo() {
        return opponentElo;
    }

    /**
     * Sets the opponent's rating.
     * @param opponentElo the opponent's rating
     */
    public void setOpponentElo(int opponentElo) {
        this.opponentElo = opponentElo;
    }

    /**
     * Returns the height of the profile pictures in pixels.
     * @return the picture size in pixels
     */
    public int getSize() {
        return size;
    }

    /**
     * Sets the height of the profile pictures in pixels.
     * @param size the picture size in pixels
     */
    public void setSize(int size) {
        this.size = size;
    }

    /**
     * Returns the background color of the player cards.
     * @return the cards' background color
     */
    public Color getBackground() {
        return background;
    }


    /**
     * Sets the background color of the player cards.
     * @param background the cards' background color
     */
    public void setBackground(Color background) {
        this.background = background;
    }
}
