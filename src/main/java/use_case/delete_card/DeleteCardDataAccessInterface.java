package use_case.delete_card;

import entity.Card;

import java.util.Optional;

public interface DeleteCardDataAccessInterface {
    boolean deckExists(int deckId);

    Optional<Card> findCard(int deckId, int cardId);

    /** Permanently removes the card from the deck. */
    void deleteCard(int deckId, int cardId, String actingUsername);
}
