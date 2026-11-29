package Battle_Folder;

public class BattleCard extends CardAbstract {
    private int charges;

    public BattleCard(ActionCard other) {
        super(other);
        this.charges = other.getCharges(); // keep the charges bought earlier
    }

    public void attack(CardAbstract target) {
        target.ModifyHealth(-getAtk());
    }

    /** Spends one charge. Returns false if there are none left. */
    public boolean useCharge() {
        if (charges == 0) {
            return false;
        }
        charges--;
        return true;
    }

    public int getCharges() {
        return charges;
    }

    @Override
    public CardAbstract nextPhase() {
        return this; // battle is the last phase
    }
}