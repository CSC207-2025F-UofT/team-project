package home.use_case.editDeck;

import java.util.ArrayList;

public interface EditDeckInputBoundary {

    /** Opens the deck screen, filled with the deck the user already has. */
    void execute(String userID);

    /** Reads the user's saved deck from the database, puts it on the board, and returns the card names. */
    ArrayList<String> retrieveDeck(String userID);

    /** Puts a card in a slot. The card is its quick name, e.g. "Flint" or "Firebolt".
     * A spell in a monster slot, or a monster in a spell slot, is rejected. */
    void addCard(int row, int col, String quickName);

    /** Empties a slot. */
    void removeCard(int row, int col);

    void saveDeck(String userID);
}