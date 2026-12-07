package Battle_Folder.Entities;

public class HandCard extends CardAbstract {
    private final String type;

    public HandCard(String name, int hp, int atk, int cost, String battleClass, String type, boolean owner,
                    int abilityCost, boolean ranged) {
        super(name, hp, atk, cost, owner, abilityCost, ranged, battleClass);
        this.type = type;
    }

    @Override
    public PrepCard nextPhase() {
        return PrepCardFactory.makeCard(this);
    }


    public String getType() {
        return type;
    }
}

class FlintHand extends HandCard {

    public FlintHand(boolean owner) {
        super("Flint", 200, 100, 1, "Archer",
                "Fire", owner, 1, true);
    }
}

class NathanielHand extends HandCard{

    public NathanielHand(boolean owner){
        super("Nathaniel", 500, 150, 1,
                "Infantry", "Normal", owner, 1, false);
    }

}