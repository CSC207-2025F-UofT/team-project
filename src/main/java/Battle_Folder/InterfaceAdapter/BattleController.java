package Battle_Folder.InterfaceAdapter;

import Battle_Folder.Entities.PrepTurn;
import Battle_Folder.UseCase.BattleInputBoundary;

/** Passes requests from the UI and game logic to the use case. */
public class BattleController {

    private final BattleInputBoundary interactor;

    public BattleController(BattleInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void start() {
        interactor.start();
    }

    /** Place a card in a slot (used by the game logic / demo setup). */
    public void placeCard(PrepTurn prepTurn, int row, int col, String name, int hp, int atk, int cost,
                          boolean canAct) {
        interactor.placeCard(prepTurn, row, col, name, hp, atk, cost, canAct);
    }

    public void moveCard(int fromRow, int fromCol, int toRow, int toCol) {
        interactor.moveCard(fromRow, fromCol, toRow, toCol);
    }

    /** Updates the ability charges of a board card. */
    public void setCharges(int row, int col, int charges) {
        interactor.setCharges(row, col, charges);
    }

    /** Shows mana on the active player's side only. Call when the turn or mana changes. */
    public void showMana(PrepTurn prepTurn, boolean blueTurn) {
        interactor.showMana(prepTurn, blueTurn);
    }

    public void endTurn() {
        interactor.endTurn();
    }
}