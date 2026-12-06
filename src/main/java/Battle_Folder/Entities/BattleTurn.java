package Battle_Folder.Entities;

public class BattleTurn extends TurnAbstract{
    private boolean blueTurn;

    public BattleTurn(boolean blueTurn){
        this.blueTurn = blueTurn;
    }

    public boolean isBlueTurn() {
        return blueTurn;
    }
}
