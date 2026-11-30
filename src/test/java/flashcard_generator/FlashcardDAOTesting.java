package flashcard_generator;

import data_access.FlashcardDAO;
import entities.Card;
import entities.Deck;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

@SuppressWarnings("ALL")
public class FlashcardDAOTesting {

  /**
   * Tests if saving a Deck with multiple cards saves properly
   */
  @Test
  void saveDeckTest() {
    FlashcardDAO dao = new FlashcardDAO();

    ArrayList<Card> cards = new ArrayList<>();
    cards.add(new Card("What course are you taking?", "CSC207"));
    cards.add(new Card("What does CA stand for?", "Clean Architecture"));

    Deck deck = new Deck("Deck for Testing", cards);

    dao.saveDeck(deck);

    Deck savedDeck = dao.loadDeck(deck.getTitle());

    assertNotNull(savedDeck);
    assertEquals(deck.getTitle(), savedDeck.getTitle());
    assertEquals(2, savedDeck.getFlashcardDeck().size());

    // Assert contents are the same

    assertEquals("What course are you taking?", savedDeck.getFlashcardDeck().get(0).getQuestion());
    assertEquals("CSC207", savedDeck.getFlashcardDeck().get(0).getAnswer());
    assertEquals("What does CA stand for?", savedDeck.getFlashcardDeck().get(1).getQuestion());
    assertEquals("Clean Architecture", savedDeck.getFlashcardDeck().get(1).getAnswer());


  }

  /**
   * Test case where multiple decks are saved, ensures that they save properly
   */
  @Test
  void saveMultipleDecksTest() {
    FlashcardDAO dao = new FlashcardDAO();

    ArrayList<Card> cards = new ArrayList<>();
    cards.add(new Card("What course are you taking?", "CSC207"));
    cards.add(new Card("What does CA stand for?", "Clean Architecture"));

    ArrayList<Card> cards2 = new ArrayList<>();
    cards2.add(new Card("Question 1", "Answer 1"));
    cards2.add(new Card("Question 2", "Answer 2"));

    Deck deck = new Deck("Deck for Testing", cards);
    Deck deck2 = new Deck("Second deck for testing", cards2);

    dao.saveDeck(deck);
    dao.saveDeck(deck2);

    Deck savedDeck = dao.loadDeck(deck.getTitle());
    Deck savedDeck2 = dao.loadDeck(deck2.getTitle());

    assertNotNull(savedDeck);
    assertEquals(deck.getTitle(), savedDeck.getTitle());
    assertEquals(2, savedDeck.getFlashcardDeck().size());

    assertNotNull(savedDeck2);
    assertEquals(deck2.getTitle(), savedDeck2.getTitle());
    assertEquals(2, savedDeck2.getFlashcardDeck().size());

    // Assert contents are the same (and diff decks have diff values)

    assertEquals("What course are you taking?", savedDeck.getFlashcardDeck().get(0).getQuestion());
    assertEquals("CSC207", savedDeck.getFlashcardDeck().get(0).getAnswer());
    assertEquals("What does CA stand for?", savedDeck.getFlashcardDeck().get(1).getQuestion());
    assertEquals("Clean Architecture", savedDeck.getFlashcardDeck().get(1).getAnswer());

    assertEquals("Question 1", savedDeck2.getFlashcardDeck().get(0).getQuestion());
    assertEquals("Answer 1", savedDeck2.getFlashcardDeck().get(0).getAnswer());
    assertEquals("Question 2", savedDeck2.getFlashcardDeck().get(1).getQuestion());
    assertEquals("Answer 2", savedDeck2.getFlashcardDeck().get(1).getAnswer());

    // Assert different titles

    assertNotEquals(savedDeck.getTitle(), savedDeck2.getTitle());


  }

  /**
   * Tests to ensure an empty deck was saved properly
   */
  @Test
  void saveEmptyDeckTest() {
    FlashcardDAO dao = new FlashcardDAO();

    ArrayList<Card> cards = new ArrayList<>();

    Deck deck = new Deck("Deck for Testing", cards);

    dao.saveDeck(deck);

    Deck savedDeck = dao.loadDeck(deck.getTitle());

    assertNotNull(savedDeck);
    assertEquals(deck.getTitle(), savedDeck.getTitle());
    assertEquals(0, savedDeck.getFlashcardDeck().size());


  }

  /**
   * Flashcard deck fails to load , tests it throws error properly.
   */
  @Test
  void failureLoadDeckTest() {

    FlashcardDAO dao = new FlashcardDAO();

    IllegalStateException exception = assertThrows(IllegalStateException.class,
        () -> dao.loadDeck("Nonexistent Deck"));

    assertEquals("Could not read file", exception.getMessage());
  }


}
