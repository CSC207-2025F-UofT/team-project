package Battle_Folder.Entities;

public class ActionCardFactory {
    public static ActionCard makeCard(PrepCard card){
        if (card.getName().equals("Flint")){
            return new FlintAction(card);
        }

        if (card.getName().equals("Nathaniel")){
            return new NathanielAction(card);
        }

        if (card.getName().equals("Kobolds")){
            return new KoboldsAction(card);
        }

        if (card.getName().equals("Erik")){
            return new ErikAction(card);
        }

        if (card.getName().equals("Eliza")){
            return new ElizaAction(card);
        }

        if (card.getName().equals("Joey")){
            return new JoeyAction(card);
        }

        if (card.getName().equals("Tavira")){
            return new TaviraAction(card);
        }

        if (card.getName().equals("Eir")){
            return new EirAction(card);
        }

        if (card.getName().equals("Fennel")){
            return new FennelAction(card);
        }

        if (card.getName().equals("Skit and Biscuit")){
            return new SkitAndBiscuitAction(card);
        }

        if (card.getName().equals("Zombies")){
            return new ZombiesAction(card);
        }

        if (card.getName().equals("Water Elemental")){
            return new WaterElementalAction(card);
        }

        if (card.getName().equals("Fire Elemental")){
            return new FireElementalAction(card);
        }

        if (card.getName().equals("Basilisk")){
            return new BasiliskAction(card);
        }

        if (card.getName().equals("Henry")){
            return new HenryAction(card);
        }

        if (card.getName().equals("Humboldt")){
            return new HumboldtAction(card);
        }

        if (card.getName().equals("Astra")){
            return new AstraAction(card);
        }

        if (card.getName().equals("Ourous")){
            return new OurousAction(card);
        }

        if (card.getName().equals("Aleister")){
            return new AleisterAction(card);
        }

        if (card.getName().equals("Ozmo")){
            return new OzmoAction(card);
        }

        if (card.getName().equals("Effron")){
            return new EffronAction(card);
        }

        if (card.getName().equals("Elias")){
            return new EliasAction(card);
        }

        if (card.getName().equals("Soren")){
            return new SorenAction(card);
        }

        if (card.getName().equals("Cleo")){
            return new CleoAction(card);
        }

        if (card.getName().equals("Ayvex")){
            return new AyvexAction(card);
        }

        if (card.getName().equals("Jax")){
            return new JaxAction(card);
        }

        if (card.getName().equals("Leroux")){
            return new LerouxAction(card);
        }

        if (card.getName().equals("Vyke")){
            return new VykeAction(card);
        }

        if (card.getName().equals("Heathrow")){
            return new HeathrowAction(card);
        }

        if (card.getName().equals("Asher")){
            return new AsherAction(card);
        }

        if (card.getName().equals("Melany")){
            return new MelanyAction(card);
        }

        if (card.getName().equals("Elzahar")){
            return new ElzaharAction(card);
        }

        if (card.getName().equals("Boris")){
            return new BorisAction(card);
        }

        if (card.getName().equals("Talia")){
            return new TaliaAction(card);
        }

        if (card.getName().equals("Jungoon")){
            return new JungoonAction(card);
        }

        throw new IllegalArgumentException(card.getName() + " does not exist!");
    }
}