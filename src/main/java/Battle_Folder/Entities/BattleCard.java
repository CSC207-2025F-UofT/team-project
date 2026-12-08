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
        return this;
    }
}

class FlintBattle extends BattleCard{
    public FlintBattle(ActionCard card){
        super(card);
    }

}

class NathanielBattle extends BattleCard{
    public NathanielBattle(ActionCard card){
        super(card);
    }

}

class KoboldsBattle extends BattleCard{
    public KoboldsBattle(ActionCard card){
        super(card);
    }

}

class ErikBattle extends BattleCard{
    public ErikBattle(ActionCard card){
        super(card);
    }

}

class ElizaBattle extends BattleCard{
    public ElizaBattle(ActionCard card){
        super(card);
    }

}

class JoeyBattle extends BattleCard{
    public JoeyBattle(ActionCard card){
        super(card);
    }

}

class TaviraBattle extends BattleCard{
    public TaviraBattle(ActionCard card){
        super(card);
    }

}

class EirBattle extends BattleCard{
    public EirBattle(ActionCard card){
        super(card);
    }

}

class FennelBattle extends BattleCard{
    public FennelBattle(ActionCard card){
        super(card);
    }

}

class SkitAndBiscuitBattle extends BattleCard{
    public SkitAndBiscuitBattle(ActionCard card){
        super(card);
    }

}

class ZombiesBattle extends BattleCard{
    public ZombiesBattle(ActionCard card){
        super(card);
    }

}

class WaterElementalBattle extends BattleCard{
    public WaterElementalBattle(ActionCard card){
        super(card);
    }

}

class FireElementalBattle extends BattleCard{
    public FireElementalBattle(ActionCard card){
        super(card);
    }

}

class BasiliskBattle extends BattleCard{
    public BasiliskBattle(ActionCard card){
        super(card);
    }

}

class HenryBattle extends BattleCard{
    public HenryBattle(ActionCard card){
        super(card);
    }

}

class HumboldtBattle extends BattleCard{
    public HumboldtBattle(ActionCard card){
        super(card);
    }

}

class AstraBattle extends BattleCard{
    public AstraBattle(ActionCard card){
        super(card);
    }

}

class OurousBattle extends BattleCard{
    public OurousBattle(ActionCard card){
        super(card);
    }

}

class AleisterBattle extends BattleCard{
    public AleisterBattle(ActionCard card){
        super(card);
    }

}

class OzmoBattle extends BattleCard{
    public OzmoBattle(ActionCard card){
        super(card);
    }

}

class EffronBattle extends BattleCard{
    public EffronBattle(ActionCard card){
        super(card);
    }

}

class EliasBattle extends BattleCard{
    public EliasBattle(ActionCard card){
        super(card);
    }

}

class SorenBattle extends BattleCard{
    public SorenBattle(ActionCard card){
        super(card);
    }

}

class CleoBattle extends BattleCard{
    public CleoBattle(ActionCard card){
        super(card);
    }

}

class AyvexBattle extends BattleCard{
    public AyvexBattle(ActionCard card){
        super(card);
    }

}

class JaxBattle extends BattleCard{
    public JaxBattle(ActionCard card){
        super(card);
    }

}

class LerouxBattle extends BattleCard{
    public LerouxBattle(ActionCard card){
        super(card);
    }

}

class VykeBattle extends BattleCard{
    public VykeBattle(ActionCard card){
        super(card);
    }

}

class HeathrowBattle extends BattleCard{
    public HeathrowBattle(ActionCard card){
        super(card);
    }

}

class AsherBattle extends BattleCard{
    public AsherBattle(ActionCard card){
        super(card);
    }

}

class MelanyBattle extends BattleCard{
    public MelanyBattle(ActionCard card){
        super(card);
    }

}

class ElzaharBattle extends BattleCard{
    public ElzaharBattle(ActionCard card){
        super(card);
    }

}

class BorisBattle extends BattleCard{
    public BorisBattle(ActionCard card){
        super(card);
    }

}

class TaliaBattle extends BattleCard{
    public TaliaBattle(ActionCard card){
        super(card);
    }

}

class JungoonBattle extends BattleCard{
    public JungoonBattle(ActionCard card){
        super(card);
    }

}