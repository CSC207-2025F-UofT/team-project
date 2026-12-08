package home.entities;

/** Good morning Will! Use this for the displays, and display these things. The abilities will be blank for now,
 * but if they aren't empty, display the ability too! Otherwise, jut make it an empty string.
 * DO not display the quick name, well just use that for the battle stuff. */
public class CardInfo {
    private final String quickName;
    private final String fullName;
    private final int abilityCost;
    private final int hp;
    private final int atk;
    private final String abilityDescription;




    public CardInfo(String quickName, String fullName, int abilityCost, int hp, int atk, String abilityDescription) {
        this.quickName = quickName;
        this.fullName = fullName;
        this.abilityCost = abilityCost;
        this.hp = hp;
        this.atk = atk;
        this.abilityDescription = abilityDescription;
    }

    public String getQuickName() {
        return quickName;
    }

    public String getFullName() {
        return fullName;
    }

    public int getAbilityCost() {
        return abilityCost;
    }

    public int getHp() {
        return hp;
    }

    public int getAtk() {
        return atk;
    }

    public String getAbilityDescription() {
        return abilityDescription;
    }
}