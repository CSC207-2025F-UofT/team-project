package Battle_Folder.Entities;

public class ActionCard extends CardAbstract {

    public ActionCard(CardAbstract other) {
        super(other);
    }

    /** Call this when the player spends AP on this card. */
    public void addCharge() {
        setCharges(getCharges() + 1);
    }

    @Override
    public CardAbstract nextPhase() {
        return BattleCardFactory.makeCard(this);
    }
}

class FlintAction extends ActionCard{
    public FlintAction(PrepCard card){
        super(card);
    }
}