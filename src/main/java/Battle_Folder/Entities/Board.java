package Battle_Folder.Entities;

import java.lang.reflect.Array;
import java.util.*;

/**
 * Entity: the battlefield and its movement rules. No Swing or AWT here.
 */
public class Board {

    // 'L' = a real slot, '.' = a gap (nothing can go there).
    // 'O' = opponent deck, 'Y' = your deck.
    // 'B' = blue (bottom) mana, 'R' = red (top) mana.
    // Edit this map to change the shape of the board.
    private static final String[] LAYOUT = {
            "LLLLL",
            ".....",
            ".LLLL",
            ".....",
            ".LLLR",
            ".....",
            "O.L.Y",
            ".....",
            "BLLL.",
            ".....",
            "LLLL.",
            ".....",
            "LLLLL"
    };

    public static final int ROWS = LAYOUT.length;
    public static final int COLS = LAYOUT[0].length();

    // null where the layout has a gap
    private final Slot[][] slots = new Slot[ROWS][COLS];
    private PrepTurn prepTurn; // saved by placeCard, used to check mana
    private BattleTurn battleTurn;
    private ActionTurn actionTurn;
    private List<CardAbstract> cardsToAction = new ArrayList<>();
    private Map<Integer, CardAbstract> disappearHandCardsB = new HashMap<>();
    private Map<Integer, CardAbstract> disappearHandCardsR = new HashMap<>();
    private Map<Integer, SpellAbstract> disappearSpellCardsB = new HashMap<>();
    private Map<Integer, SpellAbstract> disappearSpellCardsR = new HashMap<>();

    public Map<Integer, SpellAbstract> getDisappearSpellCardsR() {
        return disappearSpellCardsR;
    }

    public void setDisappearSpellCardsR(Map<Integer, SpellAbstract> disappearSpellCardsR) {
        this.disappearSpellCardsR = disappearSpellCardsR;
    }

    public Map<Integer, SpellAbstract> getDisappearSpellCardsB() {
        return disappearSpellCardsB;
    }

    public void setDisappearSpellCardsB(Map<Integer, SpellAbstract> disappearSpellCardsB) {
        this.disappearSpellCardsB = disappearSpellCardsB;
    }

    public Board() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (LAYOUT[r].charAt(c) == 'L') {
                    slots[r][c] = new Slot(r);
                } else if (LAYOUT[r].charAt(c) == 'O') {
                    slots[r][c] = new Slot(r);
                    placeDeck(r, c);
                } else if (LAYOUT[r].charAt(c) == 'Y') {
                    slots[r][c] = new Slot(r);
                    placeDeck(r, c);
                }
            }
        }
    }

    public List<CardAbstract> getCardsToAction(){
        return cardsToAction;
    }

    /** Place a card in a slot (used by the game logic / demo setup). */
    public void placeCard(PrepTurn prepTurn, int row, int col, String name, int hp, int atk, int cost, boolean canAct,
                          int abilityCost) {
        this.prepTurn = prepTurn;
        if (slots[row][col] == null) {
            throw new IllegalArgumentException("Row " + row + ", col " + col + " is a gap");
        }
        else if (LAYOUT[row].charAt(col) != 'L') {
            throw new IllegalArgumentException("Row " + row + ", col " + col + " is a deck");
        }
        else if(row == 12 || row == 0){
            boolean blue = row != 0; // the top hand is red's
            HandCard card = new HandCard(HandCardFactory.makeCard(name, blue));
            card.updateCanPlace(prepTurn);
            slots[row][col].setCard(card);
        }
        else{

            if (prepTurn.getMana() >= cost){
                boolean blue = row >= ROWS / 2;
                HandCard picked = new HandCard(HandCardFactory.makeCard(name, blue));
                slots[row][col].setCard(new BoardCard(PrepCardFactory.makeCard((Battle_Folder.Entities.HandCard)
                        picked.getCard()), canAct, "Prep"));
            }
        }
    }

    public void placeSpell(BattleTurn battleTurn, int row, int col, String name, boolean canAct) {
        this.battleTurn = battleTurn;
        if (slots[row][col] == null) {
            throw new IllegalArgumentException("Row " + row + ", col " + col + " is a gap");
        } else if (LAYOUT[row].charAt(col) != 'L') {
            throw new IllegalArgumentException("Row " + row + ", col " + col + " is a deck");
        } else if (row == 12 || row == 0) {
            boolean blue = row != 0; // the top hand is red's
            HandSpell card = new HandSpell(SpellFactory.makeSpell(name));
            card.updateCanPlace(battleTurn);
            slots[row][col].setSpell(card);
        } else {
            throw new IllegalArgumentException("Spells can only be placed in a hand row");
        }
    }

    public void setDisappearHandCardsB(Map<Integer, CardAbstract> disappearHandCardsB) {
        this.disappearHandCardsB = disappearHandCardsB;

    }

    public Map<Integer, CardAbstract> getDisappearHandCardsB() {
        return disappearHandCardsB;
    }

    public int dissapearHandCardsLen(){
        return disappearHandCardsB.size();
    }


    /** Updates the ability charges of a board card. */
    public void setCharges(int row, int col, int charges) {
        if (slots[row][col] == null || !(slots[row][col].getCard() instanceof BoardCard)) {
            throw new IllegalArgumentException("No board card at row " + row + ", col " + col);
        }
        slots[row][col].getCard().getCard().setCharges(charges);
    }

    private void placeDeck(int row, int col){
        slots[row][col].setCard(new CardAtSlot(null));
    }


    public void castSpell(int fromRow, int fromCol, int toRow, int toCol){
        if ((toRow == 12 || toRow == 0)){
            return;
        }




        Slot from = slots[fromRow][fromCol];
        Slot target = slots[toRow][toCol];
        if (battleTurn == null || from == null || target == null) {  // check for valid clicks i think
            return;
        }

        SpellAtSlot selected = from.getSpell();
        if (!(selected instanceof HandSpell) || !(target.getCard() instanceof BoardCard)) {
            return;
        }
        if (!selected.isHighlighted()) {
            return;
        }
        if (!isValidSpellTarget(fromRow, selected.getCard(), target.getCard().getCard())) {
            return;
        }

        if(selected.getCard() instanceof ChainLightning){
            castSpellOnAll(fromRow, fromCol);
            return;
        }

        if (selected.cast(target.getCard())) {
            target.clearCard();
        }
        from.clearCard();
    }

    /** Same as castSpell, but hits every valid board card: all enemies for harmful spells, all teammates otherwise. */
    public void castSpellOnAll(int fromRow, int fromCol) {
        Slot from = slots[fromRow][fromCol];
        if (battleTurn == null || from == null || !(from.getSpell() instanceof HandSpell)) {
            return;
        }

        SpellAtSlot selected = from.getSpell();
        if (!selected.isHighlighted()) {
            return;
        }

        for (int r = 1; r < ROWS - 1; r++) {
            for (int c = 0; c < COLS; c++) {
                Slot slot = slots[r][c];
                if (slot != null && slot.getCard() instanceof BoardCard
                        && isValidSpellTarget(fromRow, selected.getCard(), slot.getCard().getCard())) {
                    if (selected.cast(slot.getCard())) {
                        slot.clearCard();
                    }
                }
            }
        }
        from.clearCard();
    }

    /** Harmful spells need an enemy of the caster, other spells need a teammate. The caster owns the hand row. */
    private boolean isValidSpellTarget(int fromRow, SpellAbstract spell, CardAbstract target) {
        boolean casterIsBlue = fromRow == ROWS - 1;
        boolean sameSide = target.isOwner() == casterIsBlue;
        return spell.isHarmful() != sameSide;
    }

    /** Switches to a new battle turn and re-checks which hand spells can be cast. */
    public void setBattleTurn(BattleTurn battleTurn) {
        this.battleTurn = battleTurn;
        for (Slot[] row : slots) {
            for (Slot slot : row) {
                if (slot != null && slot.getSpell() instanceof HandSpell) {
                    ((HandSpell) slot.getSpell()).updateCanPlace(battleTurn);
                }
            }
        }
    }

    /** Moves the card in one slot to another, if the rules allow it. Playing a card costs mana. */
    public void moveCard(int fromRow, int fromCol, int toRow, int toCol) {
        if ((toRow == 12 || toRow == 0)){
            return;
        }




        Slot from = slots[fromRow][fromCol];
        Slot target = slots[toRow][toCol];
        if (prepTurn == null || from == null || target == null) {  // check for valid clicks i think
            return;
        }
        CardAtSlot selected = from.getCard();
        if (selected == null || target.getCard() != null) {
            return;
        }

        String selectedClass = selected.getCard().getBattleClass();
        if(!selectedClass.equals("General")){
            if(toCol == 0 || toCol == 4){return;}
        }
        if(selectedClass.equals("Archer") || selectedClass.equals("Mage")){
            if ((toRow != 2 && toRow != 10)){return;}
        }

        if(selectedClass.equals("Infantry")){
            if(toRow != 4 && toRow != 8){return;}
        }



        int cost = 0;
        if (selected instanceof HandCard) {
            HandCard hand = (HandCard) selected;
            hand.updateCanPlace(prepTurn); // mana may have changed
            if (!hand.canPlace || !hand.isOnOwnSide(target.row)) {
                return;
            }
            cost = hand.getCard().getCost();
        }
        if (selected.isMovable()){
            from.clearCard();
            target.setCard(selected);
            selected.lockMoveable();
            prepTurn.setMana(cost);

            // a hand card played outside the hand rows becomes a board card
            if (selected instanceof HandCard && target.row != 0 && target.row != ROWS - 1) {
                target.setCard(((HandCard) selected).toBoardCard());
                cardsToAction.add(target.getCard().getCard());
            }
            setPrepTurn(prepTurn); // re-check which hand cards are still affordable
        }
    }


    public void nextDisappearHandCards(boolean isBlue){

        for (int i = 0; i < 5; i++){
            if (isBlue && getCardAtSlot(12, i) != null) {
                disappearHandCardsB.put(i, getCardAtSlot(12, i).getCard());
                slots[12][i].clearCard();
            }
            else if(!isBlue && getCardAtSlot(0, i) != null){
                disappearHandCardsR.put(i, getCardAtSlot(0, i).getCard());
                slots[0][i].clearCard();
            }
        }


    }

    public void nextDisappearSpellCards(boolean isBlue){

        for (int i = 0; i < 5; i++){
            if (isBlue && getSpellAtSlot(12, i) != null) {
                disappearSpellCardsB.put(i, getSpellAtSlot(12, i).getCard());
                slots[12][i].clearCard();
            }
            else if(!isBlue && getSpellAtSlot(0, i) != null){
                disappearSpellCardsR.put(i, getSpellAtSlot(0, i).getCard());
                slots[0][i].clearCard();
            }
        }


    }

    /** What is in a slot, or null if it is empty or a gap. */
    public CardAtSlot getCardAtSlot(int row, int col) {
        return slots[row][col] == null ? null : slots[row][col].getCard();
    }

    /** The spell in a hand slot, or null if there isn't one. */
    public SpellAtSlot getSpellAtSlot(int row, int col) {
        return slots[row][col] == null ? null : slots[row][col].getSpell();
    }

    public String[] getLayout() {
        return LAYOUT.clone();
    }

    /** Switches to a new turn and re-checks which hand cards are affordable. */
    public void setPrepTurn(PrepTurn prepTurn) {
        this.prepTurn = prepTurn;
        for (Slot[] row : slots) {
            for (Slot slot : row) {
                if (slot != null && slot.getCard() instanceof HandCard) {
                    ((HandCard) slot.getCard()).updateCanPlace(prepTurn);
                }
            }
        }
    }
    public void setActionTurn(ActionTurn actionTurn){
        this.actionTurn = actionTurn;
    }

    public Map<Integer, CardAbstract> getDissapearHandCardsR() {
        return disappearHandCardsR;
    }

    public void setDissapearHandCardsR(Map<Integer, CardAbstract> dissapearHandCardsR) {
        this.disappearHandCardsR = dissapearHandCardsR;
    }

    public void attack(int fromRow, int fromCol, int toRow, int toCol) {
        if (getCardAtSlot(fromRow, fromCol) != null || getCardAtSlot(toRow, toCol) != null) {
            boolean targetDead = getCardAtSlot(fromRow, fromCol).attack(getCardAtSlot(toRow, toCol));
            if (targetDead){slots[toRow][toCol].clearCard();}
        }
    }

    public String endGame() {
        boolean redIn = false;
        boolean blueIn = false;
        for(int i = 2; i < 5; i += 2){
            for (int j = 0; j < 5; j++){

                if(slots[i][j] != null && slots[i][j].getCard() != null){redIn = true;}
            }
        }
        for(int i = 8; i < 12; i += 2){
            for (int j = 0; j < 5; j++){
                if(slots[i][j] != null && slots[i][j].getCard() != null){
                    blueIn = true;}
            }
        }
        if(redIn && blueIn){return "GIP";}
        if (redIn){return "Red";}
        if (blueIn){return "Blue";}
        return "Draw";
    }

    public ArrayList<String> drawCard(ArrayList<String> deck, boolean blueTurn) {
        System.out.println("drawCard: blue=" + blueTurn + ", deck=" + deck + ", battleTurn=" + battleTurn);
        int placeRow = blueTurn ? 12 : 0;
        int placeCol = 0;
        for(placeCol = 0; placeCol < COLS; placeCol++) {
            if (getCardAtSlot(placeRow, placeCol) != null || getSpellAtSlot(placeRow, placeCol) != null){
                continue;
            }
            else{break;}

        }
        if (placeCol == COLS){return deck;}

        if (deck.contains("Nathaniel")){
            CardAbstract card = HandCardFactory.makeCard("Nathaniel", blueTurn);
            placeCard(prepTurn, placeRow, placeCol, "Nathaniel", card.getHp(),
                    card.getAtk(), card.getCost(), true, card.getAbilityCost());
            deck.remove("Nathaniel");
            return deck;
        }

        else{
            if (deck.isEmpty()){return deck;}
            Random random = new Random();
            String randomCard = deck.get(random.nextInt(deck.size()));
            try {
                CardAbstract newCard = HandCardFactory.makeCard(randomCard, blueTurn);
                placeCard(prepTurn, placeRow, placeCol, newCard.getName(), newCard.getHp(),
                        newCard.getAtk(), newCard.getCost(), true, newCard.getAbilityCost());
                deck.remove(randomCard);
                return deck;
            }
            catch (IllegalArgumentException e){
                SpellAbstract spell = SpellFactory.makeSpell(randomCard);
                placeSpell(battleTurn, placeRow, placeCol, spell.getName(), true);
                deck.remove(randomCard);
                return deck;
            }
            }

        }



    private static class Slot {
        private CardAtSlot card;
        private SpellAtSlot spell;
        private final int row;

        Slot(int row) {
            this.row = row;
        }

        CardAtSlot getCard() {
            return card;
        }

        SpellAtSlot getSpell() {
            return spell;
        }

        void setCard(CardAtSlot c) {
            card = c;
        }

        void setSpell(SpellAtSlot s) {
            spell = s;
            card = null;
        }

        void clearCard() {
            card = null;
            spell = null;
        }
    }

    /** Anything in a slot. On its own it is a deck, which has no card. */
    public static class CardAtSlot {
        private CardAbstract card;
        private boolean isMovable;

        private CardAtSlot(CardAbstract card) {
            this.card = card;
            this.isMovable = false;
        }

        public CardAbstract getCard() {
            return card;
        }

        public CardAtSlot nextPhase(){
            card = card.nextPhase();
            this.updateCanAct(true);
            return this;
        }

        /** Whether this should be highlighted as usable. */
        public boolean isHighlighted() {
            return false;
        }

        public void lockMoveable(){
            isMovable = !(isMovable);
        }

        public void updateCanAct(boolean update){}

        public boolean isMovable(){return isMovable;}

        public void setCard(CardAbstract card) {
            this.card = card;
        }
        public String getPhase(){return "Hand";}

        public boolean attack(CardAtSlot attacked) {
            if(this.isHighlighted()) {
                attacked.getCard().ModifyHealth(-1 * card.getAtk());
                this.updateCanAct(false);
                return attacked.getCard().getHp() == 0;

            }
            return false;
        }
    }

    public static class SpellAtSlot{
        private SpellAbstract card;
        boolean isMovable;

        private SpellAtSlot(SpellAbstract card) {
            this.card = card;
            this.isMovable = false;
        }

        public SpellAbstract getCard() {
            return card;
        }


        /** Whether this should be highlighted as usable. */
        public boolean isHighlighted() {
            return false;
        }

        public void lockMoveable(){
            isMovable = !(isMovable);
        }

        public void updateCanAct(boolean update){}

        public boolean isMovable(){return isMovable;}

        public void setCard(SpellAbstract card) {
            this.card = card;
        }

        public boolean cast(CardAtSlot attacked) {
            if(this.isHighlighted()) {
                card.castTarget(attacked.getCard());
                this.updateCanAct(false);
                return attacked.getCard().getHp() == 0;

            }
            return false;
        }
    }



    public static class HandSpell extends SpellAtSlot{
        private boolean canPlace;



        private HandSpell(SpellAbstract spell){
            super(spell);
            lockMoveable();
            this.canPlace = false;
        }

        private BoardSpell toBoardCard(){
            return new BoardSpell(getCard(), false);
        }
        public void updateCanPlace(BattleTurn battleTurn){
            this.canPlace = battleTurn.getCastsRemaining() == 0;
            canPlace = true;
        }

        @Override
        public boolean isHighlighted() {
            return canPlace && isMovable();
        }

    }

    /** A card that is still in a hand. */
    public static class HandCard extends CardAtSlot {
        private boolean canPlace;

        private HandCard(CardAbstract card) {
            super(card);
            lockMoveable();
            this.canPlace = false;
        }

        private BoardCard toBoardCard(){
            nextPhase();
            return new BoardCard(getCard(), false, "Prep");
        }



        /** Cards can go up to the middle row, but not past it. */
        private boolean isOnOwnSide(int row){
            int middle = ROWS / 2;
            return getCard().isOwner() ? row > middle : row < middle;
        }

        public void updateCanPlace(PrepTurn prepTurn){
            this.canPlace = getCard().getCost() <= prepTurn.getMana();
        }

        @Override
        public boolean isHighlighted() {
            return canPlace && isMovable();
        }
    }

    /** A card that is on the board. */

    public static class BoardSpell extends SpellAtSlot{
        private boolean canAct;
        private BoardSpell(SpellAbstract card, boolean canAct) {
            super(card);
            this.canAct = canAct;
        }
        public void updateCanAct(boolean update){canAct = update;}
        public boolean isHighlighted() {
            return canAct;
        }

    }

    public static class BoardCard extends CardAtSlot {
        private boolean canAct;
        private String phase;
        private BoardCard(CardAbstract card, boolean canAct, String phase) {
            super(card);
            this.canAct = canAct;
            this.phase = phase;
        }
        public void updatePhase(){
            if (phase.equals("Prep")){this.phase = "Action";}
            else if(phase.equals("Action")){this.phase = "Battle";}

        }
        public void updateCanAct(boolean update){canAct = update;}
        @Override
        public CardAtSlot nextPhase(){
            setCard(getCard().nextPhase());
            updatePhase();
            updateCanAct(true);
            return this;
        }

        @Override
        public boolean isHighlighted() {
            return canAct;
        }

        @Override
        public String getPhase(){
            return phase;
        }
    }
    /** Prep is over: every card on the board becomes an action card. Hand cards and decks are left alone. */
    public void advanceToAction() {
        for (Slot[] row : slots) {
            for (Slot slot : row) {
                if (slot != null && slot.getCard() instanceof BoardCard) {
                    slot.getCard().nextPhase(); // swaps the card inside the slot
                } else if (slot != null && slot.getCard() instanceof HandCard) {slot.clearCard();}

            }
        }
    }

    public void advanceToBattle(){
        for (Slot[] row : slots) {
            for (Slot slot : row) {
                if (slot != null && slot.getCard() instanceof BoardCard) {
                    slot.getCard().nextPhase();
                }

            }
        }
    }
}