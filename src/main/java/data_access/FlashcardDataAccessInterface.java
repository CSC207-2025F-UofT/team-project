package data_access;

import entities.Deck;

public interface FlashcardDataAccessInterface {
    void saveDeck(Deck deck);

    Deck loadDeck(String deckId);
}
