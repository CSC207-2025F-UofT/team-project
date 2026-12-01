package Battle_Folder.UseCase;

import Battle_Folder.Entities.CardAbstract;
import Battle_Folder.Entities.HandCard;
import Battle_Folder.Entities.PrepCard;
import Battle_Folder.Entities.PrepTurn;

/** Everything the outside world can ask the battle to do. */
public interface BattleInputBoundary {

    /** Shows the current board. */
    void start();

    void placeCard(PrepTurn prepTurn, int row, int col, PrepCard card, boolean canAct);

    void moveCard(int fromRow, int fromCol, int toRow, int toCol);

    void setCharges(int row, int col, int charges);

    void showMana(PrepTurn prepTurn, boolean blueTurn);

    void endTurn();

    HandCard createHandCard(String name, boolean owner);

    void placeHandCard(PrepTurn prepTurn, int row, int col, HandCard handCard, boolean canAct);

    PrepCard createPrepCard(HandCard card);
}