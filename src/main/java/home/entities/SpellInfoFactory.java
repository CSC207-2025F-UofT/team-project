package home.entities;

import java.util.Arrays;

/** Factory for the spells, same style as CardInfoFactory.
 * To add a spell: add its name to NAMES and add an if for it in makeInfo. */
public class SpellInfoFactory {

    private static final String[] NAMES = {
            "Firebolt", "Healing Spring", "Chain Lightning", "Battle Cry", "Iron Skin",
            "Hex", "Battle Training", "Smite", "Soul Stealer", "Dark Pact"
    };

    /** Every spell name, so the screen can list them. */
    public static String[] allNames() {
        return NAMES.clone();
    }

    /** Whether this name is a spell (and not a monster). */
    public static boolean exists(String name) {
        return Arrays.asList(NAMES).contains(name);
    }

    public static SpellInfo makeInfo(String name){
        if (name.equals("Firebolt")){
            return new SpellInfo("Firebolt", "Firebolt", "300 Damage", true);
        }
        if (name.equals("Healing Spring")){
            return new SpellInfo("Healing Spring", "Healing Spring", "Restore 300 HP", false);
        }
        if (name.equals("Chain Lightning")){
            return new SpellInfo("Chain Lightning", "Chain Lightning", "150 Damage to every enemy", true);
        }
        if (name.equals("Battle Cry")){
            return new SpellInfo("Battle Cry", "Battle Cry", "+100 ATK permanently", false);
        }
        if (name.equals("Iron Skin")){
            return new SpellInfo("Iron Skin", "Iron Skin", "Gain 200 HP", false);
        }
        if (name.equals("Hex")){
            return new SpellInfo("Hex", "Hex", "Lose 100 ATK permanently", true);
        }
        if (name.equals("Battle Training")){
            return new SpellInfo("Battle Training", "Battle Training", "Gain 2 action charges", false);
        }
        if (name.equals("Smite")){
            return new SpellInfo("Smite", "Smite", "Kill an enemy with under 250 HP", true);
        }
        if (name.equals("Soul Stealer")){
            return new SpellInfo("Soul Stealer", "Soul Stealer", "-2 Ability Charges", true);
        }
        if (name.equals("Dark Pact")){
            return new SpellInfo("Dark Pact", "Dark Pact", "+200 ATK, lose 100 HP", false);
        }
        throw new IllegalArgumentException(name + " does not exist!");
    }
}