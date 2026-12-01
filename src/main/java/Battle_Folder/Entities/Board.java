package Battle_Folder.Entities;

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

    /** Place a card in a slot (used by the game logic / demo setup). */
    public void placeCard(PrepTurn prepTurn, int row, int col, String name, int hp, int atk, int cost, boolean canAct) {
        this.prepTurn = prepTurn;
        if (slots[row][col] == null) {
            throw new IllegalArgumentException("Row " + row + ", col " + col + " is a gap");
        }
        else if (LAYOUT[row].charAt(col) != 'L') {
            throw new IllegalArgumentException("Row " + row + ", col " + col + " is a deck");
        }
        else if(row == 12 || row == 0){
            boolean blue = row != 0; // the top hand is red's
            HandCard card = new HandCard(new PrepCard(name, hp, atk, cost, blue));
            card.updateCanPlace(prepTurn);
            slots[row][col].setCard(card);
        }
        else{
            if (prepTurn.getMana() >= cost){
                boolean blue = row >= ROWS / 2;
                slots[row][col].setCard(new BoardCard(new PrepCard(name, hp, atk, cost, blue), canAct));
            }
        }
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

    /** Moves the card in one slot to another, if the rules allow it. */
    public void moveCard(int fromRow, int fromCol, int toRow, int toCol) {
        Slot from = slots[fromRow][fromCol];
        Slot target = slots[toRow][toCol];
        if (from == null || target == null) {
            return;
        }
        CardAtSlot selected = from.getCard();
        if (selected == null || target.getCard() != null) {
            return;
        }
        if (selected instanceof HandCard) {
            HandCard hand = (HandCard) selected;
            hand.updateCanPlace(prepTurn); // mana may have changed
            if (!hand.canPlace || !hand.isOnOwnSide(target.row)) {
                return;
            }
        }
        if (selected.isMovable()){
            from.clearCard();
            target.setCard(selected);
            selected.lockMoveable();

            // a hand card played outside the hand rows becomes a board card
            if (selected instanceof HandCard && target.row != 0 && target.row != ROWS - 1) {
                target.setCard(((HandCard) selected).toBoardCard());
            }
        }
    }

    /** What is in a slot, or null if it is empty or a gap. */
    public CardAtSlot getCardAtSlot(int row, int col) {
        return slots[row][col] == null ? null : slots[row][col].getCard();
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

    private static class Slot {
        private CardAtSlot card;
        private final int row;

        Slot(int row) {
            this.row = row;
        }

        CardAtSlot getCard() {
            return card;
        }

        void setCard(CardAtSlot c) {
            card = c;
        }

        void clearCard() {
            card = null;
        }
    }

    /** Anything in a slot. On its own it is a deck, which has no card. */
    public static class CardAtSlot {
        private final CardAbstract card;
        private boolean isMovable;

        private CardAtSlot(CardAbstract card) {
            this.card = card;
            this.isMovable = false;
        }

        public CardAbstract getCard() {
            return card;
        }

        /** Whether this should be highlighted as usable. */
        public boolean isHighlighted() {
            return false;
        }

        public void lockMoveable(){
            isMovable = !(isMovable);
        }

        public boolean isMovable(){return isMovable;}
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
            return new BoardCard(getCard(), false);
        }

        /** Cards can go up to the middle row, but not past it. */
        private boolean isOnOwnSide(int row){
            int middle = ROWS / 2;
            return getCard().BlueIsOwner() ? row >= middle : row <= middle;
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
    public static class BoardCard extends CardAtSlot {
        private final boolean canAct;

        private BoardCard(CardAbstract card, boolean canAct) {
            super(card);
            this.canAct = canAct;
        }

        @Override
        public boolean isHighlighted() {
            return canAct;
        }
    }
}