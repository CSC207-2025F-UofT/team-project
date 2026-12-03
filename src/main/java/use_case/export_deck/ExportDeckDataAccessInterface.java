package use_case.export_deck;

import entity.Deck;

import java.util.Optional;

public interface ExportDeckDataAccessInterface {
    /** The deck with this id, or empty if there is none. */
    Optional<Deck> findDeck(int deckId);
}
