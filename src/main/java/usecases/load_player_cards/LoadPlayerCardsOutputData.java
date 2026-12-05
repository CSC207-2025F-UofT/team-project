package usecases.load_player_cards;

public class LoadPlayerCardsOutputData {
    private final String userPfp;
    private final String opponentPfp;
    private final String userName;
    private final String opponentName;
    private final int userElo;
    private final int opponentElo;
    private final boolean success;

    public LoadPlayerCardsOutputData(String userPfp, String opponentPfp, String userName, String opponentName, int userElo, int opponentElo, boolean success) {
        this.userPfp = userPfp;
        this.opponentPfp = opponentPfp;
        this.userName = userName;
        this.opponentName = opponentName;
        this.userElo = userElo;
        this.opponentElo = opponentElo;
        this.success = success;
    }

    /**
     * Returns the user's profile picture URL.
     * @return the user's profile picture URL
     */
    public String getUserPfp() {
        return userPfp;
    }

    /**
     * Returns the opponent's profile picture URL.
     * @return the opponent's profile picture URL
     */
    public String getOpponentPfp() {
        return opponentPfp;
    }

    /**
     * Returns the user's username.
     * @return the user's username
     */
    public String getUserName() {
        return userName;
    }

    /**
     * Returns the opponent's username.
     * @return the opponent's username
     */
    public String getOpponentName() {
        return opponentName;
    }

    /**
     * Returns the user's rating.
     * @return the user's rating
     */
    public int getUserElo() {
        return userElo;
    }

    /**
     * Returns the opponent's rating.
     * @return the opponent's rating
     */
    public int getOpponentElo() {
        return opponentElo;
    }

    /**
     * Returns whether the player information was loaded successfully.
     * @return true if loading succeeded, false otherwise
     */
    public boolean isSuccess() {
        return success;
    }
}
