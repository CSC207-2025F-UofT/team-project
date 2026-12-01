package Battle_Folder.UseCase;

import Battle_Folder.Entities.PrepTurn;

/** Everything the outside world can ask the battle to do. */
public interface BattleInputBoundary {

    /** Shows the current board. */
    void start();

    void placeCard(PrepTurn prepTurn, int row, int col, String name, int hp, int atk, int cost, boolean canAct);

    void moveCard(int fromRow, int fromCol, int toRow, int toCol);

    void setCharges(int row, int col, int charges);

    void showMana(PrepTurn prepTurn, boolean blueTurn);

    void endTurn();
}