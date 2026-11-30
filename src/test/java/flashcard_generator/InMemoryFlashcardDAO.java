package flashcard_generator;

import data_access.FlashcardDataAccessInterface;
import entities.Deck;

import java.util.HashMap;
import java.util.Map;

/**
 * In-memory implementation of FlashcardDataAccessInterface to be used for testing without creating new files.
 */
public class InMemoryFlashcardDAO implements FlashcardDataAccessInterface {

  private final
  Map<String, Deck> decks = new HashMap<>();
  @Override
  public void saveDeck(Deck deck) {
    String title = "Flashcard Deck" + (decks.size() + 1);
    deck.setTitle(title);
    decks.put(title, deck);

  }

  @Override
  public Deck loadDeck(String deckId) {
    if (!decks.containsKey(deckId)) {
      throw new IllegalStateException("Couldn't read file");
    }
    return decks.get(deckId);
  }
}
