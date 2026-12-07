package Battle_Folder.Entities;

public class PrepCard extends CardAbstract {

    public PrepCard(String name, int hp, int atk, int cost, boolean owner,
                    int abilityCost, boolean ranged, String battleClass) {

        super(name, hp, atk, cost, owner, abilityCost, ranged, battleClass);

    }

    public PrepCard(CardAbstract other) {
        super(other);
    }

    @Override
    public CardAbstract nextPhase() {
        return ActionCardFactory.makeCard(this);
    }

    public void revealAbility(){}
}

class FlintPrep extends PrepCard{

    public FlintPrep(HandCard card){
        super(card);
        setAbilityCost(1);
    }
}

