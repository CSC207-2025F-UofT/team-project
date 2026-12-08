package Battle_Folder.Entities;

public class PrepCardFactory {
    public static PrepCard makeCard(HandCard card){
        if (card.getName().equals("Flint")){
            return new FlintPrep(card);
        }

        if (card.getName().equals("Nathaniel")){
            return new NathanielPrep(card);
        }

        if (card.getName().equals("Kobolds")){
            return new KoboldsPrep(card);
        }

        if (card.getName().equals("Erik")){
            return new ErikPrep(card);
        }

        if (card.getName().equals("Eliza")){
            return new ElizaPrep(card);
        }

        if (card.getName().equals("Joey")){
            return new JoeyPrep(card);
        }

        if (card.getName().equals("Tavira")){
            return new TaviraPrep(card);
        }

        if (card.getName().equals("Eir")){
            return new EirPrep(card);
        }

        if (card.getName().equals("Fennel")){
            return new FennelPrep(card);
        }

        if (card.getName().equals("Skit and Biscuit")){
            return new SkitAndBiscuitPrep(card);
        }

        if (card.getName().equals("Zombies")){
            return new ZombiesPrep(card);
        }

        if (card.getName().equals("Water Elemental")){
            return new WaterElementalPrep(card);
        }

        if (card.getName().equals("Fire Elemental")){
            return new FireElementalPrep(card);
        }

        if (card.getName().equals("Basilisk")){
            return new BasiliskPrep(card);
        }

        if (card.getName().equals("Henry")){
            return new HenryPrep(card);
        }

        if (card.getName().equals("Humboldt")){
            return new HumboldtPrep(card);
        }

        if (card.getName().equals("Astra")){
            return new AstraPrep(card);
        }

        if (card.getName().equals("Ourous")){
            return new OurousPrep(card);
        }

        if (card.getName().equals("Aleister")){
            return new AleisterPrep(card);
        }

        if (card.getName().equals("Ozmo")){
            return new OzmoPrep(card);
        }

        if (card.getName().equals("Effron")){
            return new EffronPrep(card);
        }

        if (card.getName().equals("Elias")){
            return new EliasPrep(card);
        }

        if (card.getName().equals("Soren")){
            return new SorenPrep(card);
        }

        if (card.getName().equals("Cleo")){
            return new CleoPrep(card);
        }

        if (card.getName().equals("Ayvex")){
            return new AyvexPrep(card);
        }

        if (card.getName().equals("Jax")){
            return new JaxPrep(card);
        }

        if (card.getName().equals("Leroux")){
            return new LerouxPrep(card);
        }

        if (card.getName().equals("Vyke")){
            return new VykePrep(card);
        }

        if (card.getName().equals("Heathrow")){
            return new HeathrowPrep(card);
        }

        if (card.getName().equals("Asher")){
            return new AsherPrep(card);
        }

        if (card.getName().equals("Melany")){
            return new MelanyPrep(card);
        }

        if (card.getName().equals("Elzahar")){
            return new ElzaharPrep(card);
        }

        if (card.getName().equals("Boris")){
            return new BorisPrep(card);
        }

        if (card.getName().equals("Talia")){
            return new TaliaPrep(card);
        }

        if (card.getName().equals("Jungoon")){
            return new JungoonPrep(card);
        }

        throw new IllegalArgumentException(card.getName() + " does not exist!");
    }
}