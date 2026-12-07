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

class NathanielPrep extends PrepCard{
    public NathanielPrep(HandCard card){
        super(card);
        setAbilityCost(1);
    }
}

class KoboldsPrep extends PrepCard{
    public KoboldsPrep(HandCard card){
        super(card);
    }
}

class ErikPrep extends PrepCard{
    public ErikPrep(HandCard card){
        super(card);
    }
}

class ElizaPrep extends PrepCard{
    public ElizaPrep(HandCard card){
        super(card);
    }
}

class JoeyPrep extends PrepCard{
    public JoeyPrep(HandCard card){
        super(card);
    }
}

class TaviraPrep extends PrepCard{
    public TaviraPrep(HandCard card){
        super(card);
    }
}

class EirPrep extends PrepCard{
    public EirPrep(HandCard card){
        super(card);
    }
}

class FennelPrep extends PrepCard{
    public FennelPrep(HandCard card){
        super(card);
    }
}

class SkitAndBiscuitPrep extends PrepCard{
    public SkitAndBiscuitPrep(HandCard card){
        super(card);
    }
}

class ZombiesPrep extends PrepCard{
    public ZombiesPrep(HandCard card){
        super(card);
    }
}

class WaterElementalPrep extends PrepCard{
    public WaterElementalPrep(HandCard card){
        super(card);
    }
}

class FireElementalPrep extends PrepCard{
    public FireElementalPrep(HandCard card){
        super(card);
    }
}

class BasiliskPrep extends PrepCard{
    public BasiliskPrep(HandCard card){
        super(card);
    }
}

class HenryPrep extends PrepCard{
    public HenryPrep(HandCard card){
        super(card);
    }
}

class HumboldtPrep extends PrepCard{
    public HumboldtPrep(HandCard card){
        super(card);
    }
}

class AstraPrep extends PrepCard{
    public AstraPrep(HandCard card){
        super(card);
    }
}

class OurousPrep extends PrepCard{
    public OurousPrep(HandCard card){
        super(card);
    }
}

class AleisterPrep extends PrepCard{
    public AleisterPrep(HandCard card){
        super(card);
    }
}

class OzmoPrep extends PrepCard{
    public OzmoPrep(HandCard card){
        super(card);
    }
}

class EffronPrep extends PrepCard{
    public EffronPrep(HandCard card){
        super(card);
    }
}

class EliasPrep extends PrepCard{
    public EliasPrep(HandCard card){
        super(card);
    }
}

class SorenPrep extends PrepCard{
    public SorenPrep(HandCard card){
        super(card);
    }
}

class CleoPrep extends PrepCard{
    public CleoPrep(HandCard card){
        super(card);
    }
}

class AyvexPrep extends PrepCard{
    public AyvexPrep(HandCard card){
        super(card);
    }
}

class JaxPrep extends PrepCard{
    public JaxPrep(HandCard card){
        super(card);
    }
}

class LerouxPrep extends PrepCard{
    public LerouxPrep(HandCard card){
        super(card);
    }
}

class VykePrep extends PrepCard{
    public VykePrep(HandCard card){
        super(card);
    }
}

class HeathrowPrep extends PrepCard{
    public HeathrowPrep(HandCard card){
        super(card);
    }
}

class AsherPrep extends PrepCard{
    public AsherPrep(HandCard card){
        super(card);
    }
}

class MelanyPrep extends PrepCard{
    public MelanyPrep(HandCard card){
        super(card);
    }
}

class ElzaharPrep extends PrepCard{
    public ElzaharPrep(HandCard card){
        super(card);
    }
}

class BorisPrep extends PrepCard{
    public BorisPrep(HandCard card){
        super(card);
    }
}

class TaliaPrep extends PrepCard{
    public TaliaPrep(HandCard card){
        super(card);
    }
}

class JungoonPrep extends PrepCard{
    public JungoonPrep(HandCard card){
        super(card);
    }
}