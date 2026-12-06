package use_case.ask_assistant;

import entity.Deck;

import java.util.List;
import java.util.Optional;

/**
 * What the assistant needs to know about decks: which ones the user can pick, and what is on their
 * cards.
 */
public interface AskAssistantDeckAccess {
    /** The decks this user owns, edits or has joined. */
    List<Deck> findDecksVisibleTo(String username);

    Optional<Deck> findDeck(int deckId);
}
