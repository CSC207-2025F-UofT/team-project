package home.entities;


/**Heres our factory for these guys. Put in Capitilized first name of everyone here for the deck.  **/

public class CardInfoFactory {
    private static final String[] NAMES = {
            "Flint", "Nathaniel", "Kobolds", "Erik", "Eliza", "Joey", "Tavira", "Eir", "Fennel",
            "Skit and Biscuit", "Zombies", "Water Elemental", "Fire Elemental", "Basilisk", "Henry",
            "Humboldt", "Astra", "Ourous", "Aleister", "Ozmo", "Effron", "Elias", "Soren", "Cleo",
            "Ayvex", "Jax", "Leroux", "Vyke", "Heathrow", "Asher", "Melany", "Elzahar", "Boris",
            "Talia", "Jungoon"
    };

    public static String[] allNames() {
        return NAMES.clone();
    }


    public static CardInfo makeInfo(String name){
        if (name.equals("Flint")){
            return new CardInfo("Flint", "Flint, The Fire Archer", 1, 200, 100, "");
        }
        if (name.equals("Nathaniel")){
            return new CardInfo("Nathaniel", "Nathaniel, The Noble Sword", 1, 500, 150, "");
        }
        if (name.equals("Kobolds")){
            return new CardInfo("Kobolds", "Kobolds", 1, 100, 100, "");
        }
        if (name.equals("Erik")){
            return new CardInfo("Erik", "Erik, the Goblin", 1, 250, 100, "");
        }
        if (name.equals("Eliza")){
            return new CardInfo("Eliza", "Eliza, the Lightning Blade", 3, 500, 200, "");
        }
        if (name.equals("Joey")){
            return new CardInfo("Joey", "Joey, the Tempest Wanderer", 2, 300, 200, "");
        }
        if (name.equals("Tavira")){
            return new CardInfo("Tavira", "Tavira, the scaled champion", 2, 400, 150, "");
        }
        if (name.equals("Eir")){
            return new CardInfo("Eir", "Eir, the Valkyrie", 2, 500, 150, "");
        }
        if (name.equals("Fennel")){
            return new CardInfo("Fennel", "Fennel, the Green Mender", 2, 300, 150, "");
        }
        if (name.equals("Skit and Biscuit")){
            return new CardInfo("Skit and Biscuit", "Skit and Biscuit, the Web Cavalry", 2, 450, 200, "");
        }
        if (name.equals("Zombies")){
            return new CardInfo("Zombies", "Zombies", 1, 200, 100, "");
        }
        if (name.equals("Water Elemental")){
            return new CardInfo("Water Elemental", "Water Elemental", 2, 500, 200, "");
        }
        if (name.equals("Fire Elemental")){
            return new CardInfo("Fire Elemental", "Fire Elemental", 2, 150, 300, "");
        }
        if (name.equals("Basilisk")){
            return new CardInfo("Basilisk", "Basilisk", 2, 700, 200, "");
        }
        if (name.equals("Henry")){
            return new CardInfo("Henry", "Henry the Fisherman", 2, 600, 150, "");
        }
        if (name.equals("Humboldt")){
            return new CardInfo("Humboldt", "Humboldt, the Hermit Gnome", 1, 250, 150, "");
        }
        if (name.equals("Astra")){
            return new CardInfo("Astra", "Astra, the Astral Seer", 2, 300, 300, "");
        }
        if (name.equals("Ourous")){
            return new CardInfo("Ourous", "Ourous, the Dream Serpent", 1, 300, 150, "");
        }
        if (name.equals("Aleister")){
            return new CardInfo("Aleister", "Aleister, The Centaur", 2, 600, 300, "");
        }
        if (name.equals("Ozmo")){
            return new CardInfo("Ozmo", "Ozmo, the Shadow Child", 1, 350, 350, "");
        }
        if (name.equals("Effron")){
            return new CardInfo("Effron", "Effron, the Forgotten Slime", 3, 700, 150, "");
        }
        if (name.equals("Elias")){
            return new CardInfo("Elias", "Elias, the Monk", 2, 700, 150, "");
        }
        if (name.equals("Soren")){
            return new CardInfo("Soren", "Soren, the Skeleton Knight", 2, 700, 200, "");
        }
        if (name.equals("Cleo")){
            return new CardInfo("Cleo", "Cleo, the Poison Dragon", 3, 500, 350, "");
        }
        if (name.equals("Ayvex")){
            return new CardInfo("Ayvex", "Ayvex, the Tamed Cyclone Wyvern", 2, 300, 250, "");
        }
        if (name.equals("Jax")){
            return new CardInfo("Jax", "Jax the Oathbreaker", 1, 400, 200, "");
        }
        if (name.equals("Leroux")){
            return new CardInfo("Leroux", "Leroux, The 4-Legged Leviathan", 3, 650, 250, "");
        }
        if (name.equals("Vyke")){
            return new CardInfo("Vyke", "Vyke, the Hemomancer", 2, 350, 250, "");
        }
        if (name.equals("Heathrow")){
            return new CardInfo("Heathrow", "Heathrow, The Storm Giant", 4, 800, 350, "");
        }
        if (name.equals("Asher")){
            return new CardInfo("Asher", "Asher, the Inferno Cannoneer", 3, 650, 450, "");
        }
        if (name.equals("Melany")){
            return new CardInfo("Melany", "Melany, the Medusa", 4, 700, 250, "");
        }
        if (name.equals("Elzahar")){
            return new CardInfo("Elzahar", "Elzahar, Hell's Champion", 3, 700, 200, "");
        }
        if (name.equals("Boris")){
            return new CardInfo("Boris", "Boris, The Walking Tree", 3, 1250, 100, "");
        }
        if (name.equals("Talia")){
            return new CardInfo("Talia", "Talia, the Evil Siren", 2, 550, 150, "");
        }
        if (name.equals("Jungoon")){
            return new CardInfo("Jungoon", "Jungoon, the Thug Master", 2, 400, 100, "");
        }
        throw new IllegalArgumentException(name + " does not exist!");
    }
}