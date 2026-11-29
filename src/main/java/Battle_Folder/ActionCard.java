package Battle_Folder;

public class ActionCard extends CardAbstract {
    private int charges;

    public ActionCard(CardAbstract other) {
        super(other);
        this.charges = 0;
    }

    /** Call this when the player spends AP on this card. */
    public void addCharge() {
        charges++;
    }

    public int getCharges() {
        return charges;
    }

    @Override
    public CardAbstract nextPhase() {
        return new BattleCard(this);
    }
}