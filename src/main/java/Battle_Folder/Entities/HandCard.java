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

class KoboldsHand extends HandCard {

    public KoboldsHand(boolean owner) {
        super("Kobolds", 100, 100, 1, "Infantry",
                "Normal", owner, 1, false);
    }
}

class ErikHand extends HandCard {

    public ErikHand(boolean owner) {
        super("Erik", 250, 100, 1, "Infantry",
                "Normal", owner, 1, false);
    }
}

class ElizaHand extends HandCard {

    public ElizaHand(boolean owner) {
        super("Eliza", 500, 200, 2, "Infantry",
                "Electric", owner, 3, false);
    }
}

class JoeyHand extends HandCard {

    public JoeyHand(boolean owner) {
        super("Joey", 300, 200, 2, "Archer",
                "Electric", owner, 2, true);
    }
}

class TaviraHand extends HandCard {

    public TaviraHand(boolean owner) {
        super("Tavira", 400, 150, 2, "Infantry",
                "Fire", owner, 2, false);
    }
}

class EirHand extends HandCard {

    public EirHand(boolean owner) {
        super("Eir", 500, 150, 2, "Infantry",
                "Normal", owner, 2, false);
    }
}

class FennelHand extends HandCard {

    public FennelHand(boolean owner) {
        super("Fennel", 300, 150, 2, "Archer",
                "Forest", owner, 2, true);
    }
}

class SkitAndBiscuitHand extends HandCard {

    public SkitAndBiscuitHand(boolean owner) {
        super("Skit and Biscuit", 450, 200, 2, "Infantry",
                "Forest", owner, 2, false);
    }
}

class ZombiesHand extends HandCard {

    public ZombiesHand(boolean owner) {
        super("Zombies", 200, 100, 2, "Infantry",
                "Dark", owner, 1, false);
    }
}

class WaterElementalHand extends HandCard {

    public WaterElementalHand(boolean owner) {
        super("Water Elemental", 500, 200, 2, "Infantry",
                "Water", owner, 2, false);
    }
}

class FireElementalHand extends HandCard {

    public FireElementalHand(boolean owner) {
        super("Fire Elemental", 150, 300, 2, "Infantry",
                "Fire", owner, 2, false);
    }
}

class BasiliskHand extends HandCard {

    public BasiliskHand(boolean owner) {
        super("Basilisk", 700, 200, 2, "Infantry",
                "Dark", owner, 2, false);
    }
}

class HenryHand extends HandCard {

    public HenryHand(boolean owner) {
        super("Henry", 600, 150, 2, "Infantry",
                "Normal", owner, 2, false);
    }
}

class HumboldtHand extends HandCard {

    public HumboldtHand(boolean owner) {
        super("Humboldt", 250, 150, 2, "General",
                "Forest", owner, 1, true);
    }
}

class AstraHand extends HandCard {

    public AstraHand(boolean owner) {
        super("Astra", 300, 300, 2, "Mage",
                "Normal", owner, 2, true);
    }
}

class OurousHand extends HandCard {

    public OurousHand(boolean owner) {
        super("Ourous", 300, 150, 2, "Mage",
                "Forest", owner, 1, true);
    }
}

class AleisterHand extends HandCard {

    public AleisterHand(boolean owner) {
        super("Aleister", 600, 300, 3, "Infantry",
                "Normal", owner, 2, false);
    }
}

class OzmoHand extends HandCard {

    public OzmoHand(boolean owner) {
        super("Ozmo", 350, 350, 3, "Archer",
                "Dark", owner, 1, true);
    }
}

class EffronHand extends HandCard {

    public EffronHand(boolean owner) {
        super("Effron", 700, 150, 3, "Infantry",
                "Dark", owner, 3, false);
    }
}

class EliasHand extends HandCard {

    public EliasHand(boolean owner) {
        super("Elias", 700, 150, 3, "Infantry",
                "Normal", owner, 2, false);
    }
}

class SorenHand extends HandCard {

    public SorenHand(boolean owner) {
        super("Soren", 700, 200, 3, "Infantry",
                "Dark", owner, 2, false);
    }
}

class CleoHand extends HandCard {

    public CleoHand(boolean owner) {
        super("Cleo", 500, 350, 3, "Archer",
                "Forest", owner, 3, true);
    }
}

class AyvexHand extends HandCard {

    public AyvexHand(boolean owner) {
        super("Ayvex", 300, 250, 3, "Archer",
                "Electric", owner, 2, true);
    }
}

class JaxHand extends HandCard {

    public JaxHand(boolean owner) {
        super("Jax", 400, 200, 3, "Infantry",
                "Fire", owner, 1, false);
    }
}

class LerouxHand extends HandCard {

    public LerouxHand(boolean owner) {
        super("Leroux", 650, 250, 3, "Infantry",
                "Water", owner, 3, false);
    }
}

class VykeHand extends HandCard {

    public VykeHand(boolean owner) {
        super("Vyke", 350, 250, 3, "Mage",
                "Dark", owner, 2, true);
    }
}

class HeathrowHand extends HandCard {

    public HeathrowHand(boolean owner) {
        super("Heathrow", 800, 350, 4, "Infantry",
                "Electric", owner, 4, false);
    }
}

class AsherHand extends HandCard {

    public AsherHand(boolean owner) {
        super("Asher", 650, 450, 4, "Archer",
                "Fire", owner, 3, true);
    }
}

class MelanyHand extends HandCard {

    public MelanyHand(boolean owner) {
        super("Melany", 700, 250, 4, "Infantry",
                "Normal", owner, 4, false);
    }
}

class ElzaharHand extends HandCard {

    public ElzaharHand(boolean owner) {
        super("Elzahar", 700, 200, 4, "Infantry",
                "Dark", owner, 3, false);
    }
}

class BorisHand extends HandCard {

    public BorisHand(boolean owner) {
        super("Boris", 1250, 100, 4, "Infantry",
                "Forest", owner, 3, false);
    }
}

class TaliaHand extends HandCard {

    public TaliaHand(boolean owner) {
        super("Talia", 550, 150, 4, "Archer",
                "Water", owner, 2, true);
    }
}

class JungoonHand extends HandCard {

    public JungoonHand(boolean owner) {
        super("Jungoon", 400, 100, 4, "Mage",
                "Dark", owner, 2, true);
    }
}