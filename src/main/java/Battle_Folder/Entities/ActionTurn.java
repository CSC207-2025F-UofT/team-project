package Battle_Folder.Entities;

public class ActionTurn {
    private int APRemaining = 10;
    private boolean blueTurn;

    public ActionTurn(boolean blueTurn){
        this.blueTurn = blueTurn;
    }

    public boolean isBlueTurn() {
        return blueTurn;
    }

    public void setBlueTurn(boolean blueTurn) {
        this.blueTurn = blueTurn;
    }

    public int getAPRemaining() {
        return APRemaining;
    }

    public void setAPRemaining(int APRemaining) {
        this.APRemaining -= APRemaining;
    }
}
