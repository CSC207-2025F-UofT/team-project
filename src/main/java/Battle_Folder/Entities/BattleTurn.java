package Battle_Folder.Entities;

public class BattleTurn extends TurnAbstract{
    private boolean blueTurn;
    private int castsRemaining;

    public BattleTurn(boolean blueTurn){

        this.blueTurn = blueTurn;
        castsRemaining = 1;
    }

    public boolean isBlueTurn() {
        return blueTurn;
    }

    public void removeCast(){castsRemaining = 0;}

    public int getCastsRemaining() {
        return castsRemaining;
    }
}
