
package home.use_case.editDeck;

/** Everything the deck screen needs to draw. */
public class EditDeckOutputData {

    /** One card, monster or spell. For a monster, description is its ability (may be empty).
     * For a spell, description is its effect and the stat fields are 0. */
    public static class CardData {
        public final String quickName; // what to send back to the controller
        public final String fullName;  // what to show
        public final boolean isSpell;
        public final int abilityCost;
        public final int hp;
        public final int atk;
        public final String description;
        public final boolean harmful; // spells only: true = targets enemies

        public CardData(String quickName, String fullName, boolean isSpell, int abilityCost,
                        int hp, int atk, String description, boolean harmful) {
            this.quickName = quickName;
            this.fullName = fullName;
            this.isSpell = isSpell;
            this.abilityCost = abilityCost;
            this.hp = hp;
            this.atk = atk;
            this.description = description;
            this.harmful = harmful;
        }
    }

    public final String[] layout;
    public final CardData[][] slots;   // the card in each slot, null where it is empty or a gap
    public final CardData[] monsters;  // every monster that can be picked
    public final CardData[] spells;    // every spell that can be picked
    public final int result;           // after adding a card: 0 = added, 1 = wrong type, 2 = not a slot. -1 = no card was added
    public final CardData attempted;   // the card that was just added or rejected, or null

    public EditDeckOutputData(String[] layout, CardData[][] slots, CardData[] monsters, CardData[] spells,
                              int result, CardData attempted) {
        this.layout = layout;
        this.slots = slots;
        this.monsters = monsters;
        this.spells = spells;
        this.result = result;
        this.attempted = attempted;
    }
}
