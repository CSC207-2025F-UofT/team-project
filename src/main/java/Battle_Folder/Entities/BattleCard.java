package Battle_Folder.Entities;

public class BattleCard extends CardAbstract {

    public BattleCard(ActionCard other) {
        super(other);
    }

    public void attack(CardAbstract target) {
        target.ModifyHealth(-getAtk());
    }

    /** Spends one charge. Returns false if there are none left. */
    public boolean useCharge() {
        if (getCharges() == 0) {
            return false;
        }
        setCharges(getCharges() - 1);
        return true;
    }

    @Override
    public CardAbstract nextPhase() {
        return this; // battle is the last phase
    }
}