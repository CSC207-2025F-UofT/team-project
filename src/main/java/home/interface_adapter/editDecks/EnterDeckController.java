package home.interface_adapter.editDecks;

import home.use_case.editDeck.EditDeckInputBoundary;

/** Passes requests from the deck screen to the use case. */
public class EnterDeckController {

    private final EditDeckInputBoundary interactor;

    public EnterDeckController(EditDeckInputBoundary interactor) {
        this.interactor = interactor;
    }

    /** Opens the deck screen, filled with the deck the user already has. */
    public void execute(String userID) {
        interactor.execute(userID);
    }

    /** Puts the card with this quick name in a slot. */
    public void addCard(int row, int col, String quickName) {
        interactor.addCard(row, col, quickName);
    }

    /** Empties a slot. */
    public void removeCard(int row, int col) {
        interactor.removeCard(row, col);
    }

    public void saveDeck(String userID) {
        interactor.saveDeck(userID);
    }
}