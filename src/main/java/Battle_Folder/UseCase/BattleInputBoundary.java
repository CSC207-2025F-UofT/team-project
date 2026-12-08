package Battle_Folder.UseCase;

import Battle_Folder.Entities.*;

/** Everything the outside world can ask the battle to do. */
public interface BattleInputBoundary {

    /** Shows the current board. */
    void start(String[] creaturesB, String[] spellsB, String[] creaturesR, String[] spellsR);

    void placeCard(PrepTurn prepTurn, int row, int col, PrepCard card, boolean canAct);

    void moveCard(int fromRow, int fromCol, int toRow, int toCol);

    void setCharges(int row, int col, int charges);

    void showMana(TurnAbstract turn, boolean blueTurn);

    void endTurn();

    HandCard createHandCard(String name, boolean owner);

    void placeHandCard(PrepTurn prepTurn, int row, int col, HandCard handCard, boolean canAct);

    PrepCard createPrepCard(HandCard card);

    void buyAbility(int row, int col);

    boolean isInPrep();

    boolean isInAction();
    
    boolean isInBattle();

    void attack(int fromRow, int fromCol, int toRow, int toCol);

    void castSpell(int fromRow, int fromCol, int toRow, int toCol);
}