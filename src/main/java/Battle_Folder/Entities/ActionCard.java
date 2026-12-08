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

class NathanielAction extends ActionCard{
    public NathanielAction(PrepCard card){
        super(card);
    }
}

class KoboldsAction extends ActionCard{
    public KoboldsAction(PrepCard card){
        super(card);
    }
}

class ErikAction extends ActionCard{
    public ErikAction(PrepCard card){
        super(card);
    }
}

class ElizaAction extends ActionCard{
    public ElizaAction(PrepCard card){
        super(card);
    }
}

class JoeyAction extends ActionCard{
    public JoeyAction(PrepCard card){
        super(card);
    }
}

class TaviraAction extends ActionCard{
    public TaviraAction(PrepCard card){
        super(card);
    }
}

class EirAction extends ActionCard{
    public EirAction(PrepCard card){
        super(card);
    }
}

class FennelAction extends ActionCard{
    public FennelAction(PrepCard card){
        super(card);
    }
}

class SkitAndBiscuitAction extends ActionCard{
    public SkitAndBiscuitAction(PrepCard card){
        super(card);
    }
}

class ZombiesAction extends ActionCard{
    public ZombiesAction(PrepCard card){
        super(card);
    }
}

class WaterElementalAction extends ActionCard{
    public WaterElementalAction(PrepCard card){
        super(card);
    }
}

class FireElementalAction extends ActionCard{
    public FireElementalAction(PrepCard card){
        super(card);
    }
}

class BasiliskAction extends ActionCard{
    public BasiliskAction(PrepCard card){
        super(card);
    }
}

class HenryAction extends ActionCard{
    public HenryAction(PrepCard card){
        super(card);
    }
}

class HumboldtAction extends ActionCard{
    public HumboldtAction(PrepCard card){
        super(card);
    }
}

class AstraAction extends ActionCard{
    public AstraAction(PrepCard card){
        super(card);
    }
}

class OurousAction extends ActionCard{
    public OurousAction(PrepCard card){
        super(card);
    }
}

class AleisterAction extends ActionCard{
    public AleisterAction(PrepCard card){
        super(card);
    }
}

class OzmoAction extends ActionCard{
    public OzmoAction(PrepCard card){
        super(card);
    }
}

class EffronAction extends ActionCard{
    public EffronAction(PrepCard card){
        super(card);
    }
}

class EliasAction extends ActionCard{
    public EliasAction(PrepCard card){
        super(card);
    }
}

class SorenAction extends ActionCard{
    public SorenAction(PrepCard card){
        super(card);
    }
}

class CleoAction extends ActionCard{
    public CleoAction(PrepCard card){
        super(card);
    }
}

class AyvexAction extends ActionCard{
    public AyvexAction(PrepCard card){
        super(card);
    }
}

class JaxAction extends ActionCard{
    public JaxAction(PrepCard card){
        super(card);
    }
}

class LerouxAction extends ActionCard{
    public LerouxAction(PrepCard card){
        super(card);
    }
}

class VykeAction extends ActionCard{
    public VykeAction(PrepCard card){
        super(card);
    }
}

class HeathrowAction extends ActionCard{
    public HeathrowAction(PrepCard card){
        super(card);
    }
}

class AsherAction extends ActionCard{
    public AsherAction(PrepCard card){
        super(card);
    }
}

class MelanyAction extends ActionCard{
    public MelanyAction(PrepCard card){
        super(card);
    }
}

class ElzaharAction extends ActionCard{
    public ElzaharAction(PrepCard card){
        super(card);
    }
}

class BorisAction extends ActionCard{
    public BorisAction(PrepCard card){
        super(card);
    }
}

class TaliaAction extends ActionCard{
    public TaliaAction(PrepCard card){
        super(card);
    }
}

class JungoonAction extends ActionCard{
    public JungoonAction(PrepCard card){
        super(card);
    }
}