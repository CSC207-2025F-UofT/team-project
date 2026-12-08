package Battle_Folder.InterfaceAdapter;

import Battle_Folder.Entities.*;
import Battle_Folder.UseCase.BattleInputBoundary;

/** Passes requests from the UI and game logic to the use case. */
public class BattleController {

    private final BattleInputBoundary interactor;

    public BattleController(BattleInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void start(String[] creaturesB, String[] spellsB, String[] creaturesR, String[] spellsR) {
        interactor.start(creaturesB, spellsB, creaturesR, spellsR);
    }

    /** Place a card in a slot (used by the game logic / demo setup). */
    public void placeHandCard(PrepTurn prepTurn, int row, int col, String card,
                          boolean canAct) {
        boolean owner = row == 12;
        interactor.placeHandCard(prepTurn, row, col, createHandCard(card, owner), canAct);
    }
    public void placeCard(PrepTurn prepTurn, int row, int col, HandCard card,
                          boolean canAct) {
        boolean owner = card.isOwner();

        interactor.placeCard(prepTurn, row, col, createPrepCard(card), canAct);
    }
    private HandCard createHandCard(String name, boolean owner){
        return interactor.createHandCard(name, owner);
    }
    private PrepCard createPrepCard(HandCard card){return interactor.createPrepCard(card);}
    public void moveCard(int fromRow, int fromCol, int toRow, int toCol) {
        if (!inBattle()){
        interactor.moveCard(fromRow, fromCol, toRow, toCol);}
        else{interactor.castSpell(fromRow, fromCol, toRow, toCol);}
    }

    /** Updates the ability charges of a board card. */
    public void setCharges(int row, int col, int charges) {
        interactor.setCharges(row, col, charges);
    }

    /** Shows mana on the active player's side only. Call when the turn or mana changes. */
    public void showMana(TurnAbstract turn, boolean blueTurn) {
        interactor.showMana(turn, blueTurn);
    }

    public void endTurn() {
        interactor.endTurn();
    }

    public void buyAbility(int row, int col){
        interactor.buyAbility(row, col);}

    public boolean inPrep(){return interactor.isInPrep();}

    public boolean inAction(){return interactor.isInAction();}

    public boolean inBattle() {return interactor.isInBattle();}

    public void attack(int fromRow, int fromCol, int toRow, int toCol) {
        if (fromRow == 12 || fromRow == 0){
            interactor.castSpell(fromRow, fromCol, toRow, toCol);
            return;
        }
        interactor.attack(fromRow, fromCol, toRow, toCol);
    }
}