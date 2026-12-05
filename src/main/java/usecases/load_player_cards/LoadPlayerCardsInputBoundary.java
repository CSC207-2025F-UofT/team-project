package usecases.load_player_cards;

public interface LoadPlayerCardsInputBoundary {

    /**
     * Loads both player's names and ratings.
     * @param inputData the white and black players' usernames and ratings
     */
    public void execute(LoadPlayerCardsInputData inputData);
}
