package Battle_Folder.Entities;

public class HandCardFactory{


    public static HandCard makeCard(String name, boolean owner){
        if (name.equals("Flint")){
            return new FlintHand(owner);
        }

        if (name.equals("Nathaniel")){
            return new NathanielHand(owner);
        }

        if (name.equals("Kobolds")){
            return new KoboldsHand(owner);
        }

        if (name.equals("Erik")){
            return new ErikHand(owner);
        }

        if (name.equals("Eliza")){
            return new ElizaHand(owner);
        }

        if (name.equals("Joey")){
            return new JoeyHand(owner);
        }

        if (name.equals("Tavira")){
            return new TaviraHand(owner);
        }

        if (name.equals("Eir")){
            return new EirHand(owner);
        }

        if (name.equals("Fennel")){
            return new FennelHand(owner);
        }

        if (name.equals("Skit and Biscuit")){
            return new SkitAndBiscuitHand(owner);
        }

        if (name.equals("Zombies")){
            return new ZombiesHand(owner);
        }

        if (name.equals("Water Elemental")){
            return new WaterElementalHand(owner);
        }

        if (name.equals("Fire Elemental")){
            return new FireElementalHand(owner);
        }

        if (name.equals("Basilisk")){
            return new BasiliskHand(owner);
        }

        if (name.equals("Henry")){
            return new HenryHand(owner);
        }

        if (name.equals("Humboldt")){
            return new HumboldtHand(owner);
        }

        if (name.equals("Astra")){
            return new AstraHand(owner);
        }

        if (name.equals("Ourous")){
            return new OurousHand(owner);
        }

        if (name.equals("Aleister")){
            return new AleisterHand(owner);
        }

        if (name.equals("Ozmo")){
            return new OzmoHand(owner);
        }

        if (name.equals("Effron")){
            return new EffronHand(owner);
        }

        if (name.equals("Elias")){
            return new EliasHand(owner);
        }

        if (name.equals("Soren")){
            return new SorenHand(owner);
        }

        if (name.equals("Cleo")){
            return new CleoHand(owner);
        }

        if (name.equals("Ayvex")){
            return new AyvexHand(owner);
        }

        if (name.equals("Jax")){
            return new JaxHand(owner);
        }

        if (name.equals("Leroux")){
            return new LerouxHand(owner);
        }

        if (name.equals("Vyke")){
            return new VykeHand(owner);
        }

        if (name.equals("Heathrow")){
            return new HeathrowHand(owner);
        }

        if (name.equals("Asher")){
            return new AsherHand(owner);
        }

        if (name.equals("Melany")){
            return new MelanyHand(owner);
        }

        if (name.equals("Elzahar")){
            return new ElzaharHand(owner);
        }

        if (name.equals("Boris")){
            return new BorisHand(owner);
        }

        if (name.equals("Talia")){
            return new TaliaHand(owner);
        }

        if (name.equals("Jungoon")){
            return new JungoonHand(owner);
        }

        throw new IllegalArgumentException(name + " does not exist!");
    }

}