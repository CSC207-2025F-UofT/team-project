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
}
