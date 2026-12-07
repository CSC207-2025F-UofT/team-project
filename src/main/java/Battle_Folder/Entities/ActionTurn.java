package Battle_Folder.Entities;

public class ActionTurn extends TurnAbstract{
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
    /** this sets it to current - input **/
    public void setAPRemaining(int APRemaining) {
        this.APRemaining -= APRemaining;
    }
}

