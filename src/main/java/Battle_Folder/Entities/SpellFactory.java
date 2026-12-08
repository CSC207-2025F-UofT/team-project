package Battle_Folder.Entities;

public class SpellFactory {

    public static SpellAbstract makeSpell(String name) {
        if (name.equals("Firebolt")) {
            return new Firebolt();
        }

        if (name.equals("Healing Spring")) {
            return new HealingSpring();
        }

        if (name.equals("Chain Lightning")) {
            return new ChainLightning();
        }

        if (name.equals("Battle Cry")) {
            return new BattleCry();
        }

        if (name.equals("Iron Skin")) {
            return new IronSkin();
        }

        if (name.equals("Hex")) {
            return new Hex();
        }

        if (name.equals("Battle Training")) {
            return new BattleTraining();
        }

        if (name.equals("Smite")) {
            return new Smite();
        }

        if (name.equals("Soul Stealer")) {
            return new SoulStealer();
        }

        if (name.equals("Dark Pact")) {
            return new DarkPact();
        }

        throw new IllegalArgumentException(name + " does not exist!");
    }

}