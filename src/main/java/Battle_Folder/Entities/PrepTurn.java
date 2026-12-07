package Battle_Folder.Entities;

public class PrepTurn extends TurnAbstract{
    private boolean blueTurn;
    private int turnNumber;
    private int mana;

    public PrepTurn(boolean blueTurn, int turnNumber){
        this.blueTurn = blueTurn;
        this.turnNumber = turnNumber;
        this.mana = turnNumber;
    }

    public int getMana(){
        return mana;
    }

    public boolean isBlueTurn() {
        return blueTurn;
    }

    public int getTurnNumber() {
        return turnNumber;
    }

    public void setMana(int mana) {
        this.mana -= mana;
    }

    public void resetMana(){
        mana = 0;
    }
}
