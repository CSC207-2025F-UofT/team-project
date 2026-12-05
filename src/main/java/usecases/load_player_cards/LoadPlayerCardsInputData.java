package usecases.load_player_cards;

public class LoadPlayerCardsInputData {
    private String whiteName;
    private String blackName;
    private int whiteElo;
    private int blackElo;

    public LoadPlayerCardsInputData(String whiteName, String blackName, int whiteElo, int blackElo) {
        this.whiteName = whiteName;
        this.blackName = blackName;
        this.whiteElo = whiteElo;
        this.blackElo = blackElo;
    }

    /**
     * Returns white player's username.
     * @return the white player's username
     */
    public String getWhiteName() {
        return whiteName;
    }

    /**
     * Returns black player's username.
     * @return the black player's username
     */
    public String getBlackName() {
        return blackName;
    }

    /**
     * Returns white player's ELO rating.
     * @return the white player's rating
     */
    public int getWhiteElo() {
        return whiteElo;
    }

    /**
     * Returns black player's ELO rating.
     * @return the black player's rating
     */
    public int getBlackElo() {
        return blackElo;
    }
}
