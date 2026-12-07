package Battle_Folder.Entities;

public class BattleCardFactory {
    public static BattleCard makeCard(ActionCard card){
        if (card.getName().equals("Flint")){
            return new FlintBattle(card);
        }
        if (card.getName().equals("Nathaniel")){
            return new NathanielBattle(card);
        }
        if (card.getName().equals("Kobolds")){
            return new KoboldsBattle(card);
        }
        if (card.getName().equals("Erik")){
            return new ErikBattle(card);
        }
        if (card.getName().equals("Eliza")){
            return new ElizaBattle(card);
        }
        if (card.getName().equals("Joey")){
            return new JoeyBattle(card);
        }
        if (card.getName().equals("Tavira")){
            return new TaviraBattle(card);
        }
        if (card.getName().equals("Eir")){
            return new EirBattle(card);
        }
        if (card.getName().equals("Fennel")){
            return new FennelBattle(card);
        }
        if (card.getName().equals("Skit and Biscuit")){
            return new SkitAndBiscuitBattle(card);
        }
        if (card.getName().equals("Zombies")){
            return new ZombiesBattle(card);
        }
        if (card.getName().equals("Water Elemental")){
            return new WaterElementalBattle(card);
        }
        if (card.getName().equals("Fire Elemental")){
            return new FireElementalBattle(card);
        }
        if (card.getName().equals("Basilisk")){
            return new BasiliskBattle(card);
        }
        if (card.getName().equals("Henry")){
            return new HenryBattle(card);
        }
        if (card.getName().equals("Humboldt")){
            return new HumboldtBattle(card);
        }
        if (card.getName().equals("Astra")){
            return new AstraBattle(card);
        }
        if (card.getName().equals("Ourous")){
            return new OurousBattle(card);
        }
        if (card.getName().equals("Aleister")){
            return new AleisterBattle(card);
        }
        if (card.getName().equals("Ozmo")){
            return new OzmoBattle(card);
        }
        if (card.getName().equals("Effron")){
            return new EffronBattle(card);
        }
        if (card.getName().equals("Elias")){
            return new EliasBattle(card);
        }
        if (card.getName().equals("Soren")){
            return new SorenBattle(card);
        }
        if (card.getName().equals("Cleo")){
            return new CleoBattle(card);
        }
        if (card.getName().equals("Ayvex")){
            return new AyvexBattle(card);
        }
        if (card.getName().equals("Jax")){
            return new JaxBattle(card);
        }
        if (card.getName().equals("Leroux")){
            return new LerouxBattle(card);
        }
        if (card.getName().equals("Vyke")){
            return new VykeBattle(card);
        }
        if (card.getName().equals("Heathrow")){
            return new HeathrowBattle(card);
        }
        if (card.getName().equals("Asher")){
            return new AsherBattle(card);
        }
        if (card.getName().equals("Melany")){
            return new MelanyBattle(card);
        }
        if (card.getName().equals("Elzahar")){
            return new ElzaharBattle(card);
        }
        if (card.getName().equals("Boris")){
            return new BorisBattle(card);
        }
        if (card.getName().equals("Talia")){
            return new TaliaBattle(card);
        }
        if (card.getName().equals("Jungoon")){
            return new JungoonBattle(card);
        }
        throw new IllegalArgumentException(card.getName() + " does not exist!");
    }
}