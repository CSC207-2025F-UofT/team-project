package use_case.add_card;

import entity.Card;

public interface AddCardDataAccessInterface {

  /**
   * Checks whether a deck exists.
   *
   * @param deckId the ID of the deck to look for
   * @return true if the deck exists, false otherwise
   */
  boolean deckExists(int deckId);

  /**
   * Creates a new, unused card ID.
   *
   * @return an ID that no other card has
   */
  int generateCardId();

  /**
   * Saves the card to the database.
   *
   * @param deckId the ID of the deck to which the card belongs
   * @param card the card to be saved
   * @param actingUsername the user adding the card; must have permission to edit the deck
   */
  void saveCard(int deckId, Card card, String actingUsername);
}
