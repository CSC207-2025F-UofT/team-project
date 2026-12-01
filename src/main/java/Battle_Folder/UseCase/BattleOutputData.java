package Battle_Folder.UseCase;

/** A plain snapshot of the battle, passed to the presenter. */
public class BattleOutputData {

    public static class CardData {
        public final String name;
        public final int hp;
        public final int atk;
        public final int cost;
        public final int charges;
        public final boolean inHand;
        public final boolean ready;

        public CardData(String name, int hp, int atk, int cost, int charges, boolean inHand, boolean ready) {
            this.name = name;
            this.hp = hp;
            this.atk = atk;
            this.cost = cost;
            this.charges = charges;
            this.inHand = inHand;
            this.ready = ready;
        }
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