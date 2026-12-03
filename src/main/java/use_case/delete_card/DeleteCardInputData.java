package use_case.delete_card;

public class DeleteCardInputData {
    private final int deckId;
    private final int cardId;

    public DeleteCardInputData(int deckId, int cardId) {
        this.deckId = deckId;
        this.cardId = cardId;
    }

    public int getDeckId() {
        return deckId;
    }

    public int getCardId() {
        return cardId;
    }
}
