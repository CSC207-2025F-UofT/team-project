package Battle_Folder.UseCase;

/** A plain snapshot of the battle, passed to the presenter. */
public class BattleOutputData {

    public static class CardData {
        public final String name;
        public final int hp;
        public final int atk;
        public final int cost;
        public final int charges;
        public final int abilityCost;
        public final boolean inHand;
        public final boolean onFieldPrep;
        public final boolean onFieldAction;
        public final boolean onFieldBattle;
        public final boolean ready;
        public boolean onFieldSpell = false;
        public String spellEffect = "";
        public boolean harmful = false;

        public CardData(String name, int hp, int atk, int cost, int charges, int abilityCost, boolean inHand, boolean onFieldPrep, boolean onFieldAction, boolean onFieldBattle, boolean ready) {
            this.name = name;
            this.hp = hp;
            this.atk = atk;
            this.cost = cost;
            this.charges = charges;
            this.abilityCost = abilityCost;
            this.inHand = inHand;
            this.onFieldPrep = onFieldPrep;
            this.onFieldAction = onFieldAction;
            this.onFieldBattle = onFieldBattle;
            this.ready = ready;
        }

        public void setSpellEffect(String spellEffect){
            onFieldSpell = true;
            this.spellEffect = spellEffect;}
        public void setHarmful(boolean harmful){this.harmful = harmful;}
    }

    public final String[] layout;
    public final CardData[][] cards; // null where there is no card
    public final Integer blueMana;   // null when it should be hidden
    public final Integer redMana;    // null when it should be hidden

    public BattleOutputData(String[] layout, CardData[][] cards, Integer blueMana, Integer redMana) {
        this.layout = layout;
        this.cards = cards;
        this.blueMana = blueMana;
        this.redMana = redMana;
    }
}