package Battle_Folder;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Battlefield screen with a board that has gaps in it.
 * Click a card to select it, click an empty slot to teleport it there.
 * Highlight colors show card state.
 */
public class BattlePanel extends JPanel {

    // 'L' = a real slot, '.' = a gap (nothing can go there).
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

    static final Color CAN_ACT = new Color(60, 180, 75);
    static final Color SELECTED = new Color(240, 200, 0);
    static final Color IDLE = new Color(90, 90, 90);

    private enum Owner { YOU, OPPONENT }

    // mana displays: 'B' = blue (bottom), 'R' = red (top)
    private final JLabel blueMana = new JLabel("", SwingConstants.CENTER);
    private final JLabel redMana = new JLabel("", SwingConstants.CENTER);

    // null where the layout has a gap
    private final Slot[][] slots = new Slot[ROWS][COLS];
    private DeckView selected;
    private PrepTurn prepTurn; // saved by placeCard, used to check mana

    public BattlePanel() {
        setLayout(new GridLayout(ROWS, COLS, 10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(new Color(30, 30, 40));


        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (LAYOUT[r].charAt(c) == 'L') {
                    slots[r][c] = new Slot(r);
                    add(slots[r][c]);
                } else if (LAYOUT[r].charAt(c) == 'O'){
                    slots[r][c] = new Slot(r);
                    add(slots[r][c]);
                    placeDeck("Opponent Deck", r, c);
                } else if (LAYOUT[r].charAt(c) == 'Y') {
                    slots[r][c] = new Slot(r);
                    add(slots[r][c]);
                    placeDeck("Your Deck", r, c);
                } else if (LAYOUT[r].charAt(c) == 'B') {
                    blueMana.setForeground(Color.WHITE);
                    add(blueMana);
                } else if (LAYOUT[r].charAt(c) == 'R') {
                    redMana.setForeground(Color.WHITE);
                    add(redMana);
                }

                else {
                    JPanel gap = new JPanel();
                    gap.setOpaque(false);
                    gap.setName("gap");
                    add(gap);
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
        else if(row == 12 || row == 0){
            Owner owner = (row == 0) ? Owner.OPPONENT : Owner.YOU; // top hand is the opponent's
            HandView card = new HandView(owner, name, hp, atk, cost);
            card.updateCanPlace(prepTurn);
            slots[row][col].setCard(card);
        }
        else{
            if (prepTurn.getMana() >= cost){
                slots[row][col].setCard(new CardView(name, hp, atk, canAct));
            }
        }
    }
    /** Updates the ability charges shown on a board card. */
    public void setCharges(int row, int col, int charges) {
        if (slots[row][col] == null || !(slots[row][col].getCard() instanceof CardView)) {
            throw new IllegalArgumentException("No board card at row " + row + ", col " + col);
        }
        ((CardView) slots[row][col].getCard()).setCharges(charges);
    }

    /** Shows mana on the active player's side only. Call when the turn or mana changes. */
    public void showMana(PrepTurn prepTurn, boolean blueTurn) {
        String text = "Mana " + prepTurn.getMana();
        blueMana.setText(blueTurn ? text : "");
        redMana.setText(blueTurn ? "" : text);
    }

    private void placeDeck(String name, int row, int col){
        slots[row][col].setCard(new DeckView(name));
    }

    private void select(DeckView card) {
        DeckView previous = selected;
        selected = card;
        if (previous != null) {
            previous.refreshBorder();
        }
        card.refreshBorder();
    }

    private void moveSelectedTo(Slot target) {
        if (selected == null || target.getCard() != null) {
            return;
        }
        if (selected instanceof HandView) {
            HandView hand = (HandView) selected;
            hand.updateCanPlace(prepTurn); // mana may have changed
            if (!hand.canPlace || !hand.isOnOwnSide(target.row)) {
                return;
            }
        }
        if (selected.isMovable()){
            Slot from = (Slot) selected.getParent();
            from.clearCard();
            target.setCard(selected);
            DeckView moved = selected;
            selected.lockMoveable();
            selected = null;
            moved.refreshBorder();

            // a hand card played outside the hand rows becomes a board card
            if (moved instanceof HandView && target.row != 0 && target.row != ROWS - 1) {
                target.clearCard();
                target.setCard(((HandView) moved).toBoardCard());
            }

        }}

    private class Slot extends JPanel {
        private DeckView card;
        private final int row;

        Slot(int row) {
            this.row = row;
            setLayout(new BorderLayout());
            setBackground(new Color(45, 45, 60));
            setBorder(BorderFactory.createLineBorder(new Color(70, 70, 90)));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    moveSelectedTo(Slot.this);
                }
            });
        }

        DeckView getCard() {
            return card;
        }

        void setCard(DeckView c) {
            card = c;
            add(c, BorderLayout.CENTER);
            revalidate();
            repaint();
        }

        void clearCard() {
            if (card != null) {
                remove(card);
                card = null;
            }
            revalidate();
            repaint();
        }
    }

    /** Visual for one card. */

    private class DeckView extends JPanel{
        private boolean isMovable;
        public DeckView(String name){
            this.isMovable = false;
            setLayout(new GridLayout(3, 1));
            setBackground(new Color(12, 67, 67));
            add(new JLabel(name, SwingConstants.CENTER));
        }
        void refreshBorder(){}
        public void lockMoveable(){
            isMovable = !(isMovable);

        }
        public boolean isMovable(){return isMovable;}
    }

    private class HandView extends DeckView{
        private boolean canPlace;
        private final int costToPlace;
        private final Owner owner;
        private final String cardName;
        private final int hp;
        private final int atk;


        HandView(Owner owner, String name, int hp, int atk, int costToPlace){
            super(name);
            this.owner = owner;
            this.cardName = name;
            this.hp = hp;
            this.atk = atk;
            lockMoveable();
            this.canPlace = false;
            this.costToPlace = costToPlace;
            setLayout(new GridLayout(4, 1));
            setBackground(new Color(235, 225, 200));
            add(new JLabel("Cost " + costToPlace, SwingConstants.CENTER));
            add(new JLabel("HP " + hp, SwingConstants.CENTER));
            add(new JLabel("ATK " + atk, SwingConstants.CENTER));
            refreshBorder();
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    select(HandView.this);
                }
            });
        }

        CardView toBoardCard(){
            return new CardView(cardName, hp, atk, false);
        }

        /** Cards can go up to the middle row, but not past it. */
        boolean isOnOwnSide(int row){
            int middle = ROWS / 2;
            return owner == Owner.YOU ? row >= middle : row <= middle;
        }

        public void updateCanPlace(PrepTurn prepTurn){
            this.canPlace = costToPlace <= prepTurn.getMana();
            refreshBorder();
        }

        void refreshBorder() {
            Color color = IDLE;
            if (this == selected) {
                color = SELECTED;
            } else if (canPlace && isMovable()) {
                color = CAN_ACT;
            }
            setBorder(BorderFactory.createLineBorder(color, 4));
        }
    }

    private class CardView extends DeckView {
        private final boolean canAct;
        private final JLabel chargesLabel = new JLabel("Charges 0", SwingConstants.CENTER);

        CardView(String name, int hp, int atk, boolean canAct) {
            super(name);
            this.canAct = canAct;
            setLayout(new GridLayout(4, 1));
            setBackground(new Color(235, 225, 200));
            add(chargesLabel);
            add(new JLabel("HP " + hp, SwingConstants.CENTER));
            add(new JLabel("ATK " + atk, SwingConstants.CENTER));
            refreshBorder();
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    select(CardView.this);
                }
            });
        }

        void setCharges(int charges) {
            chargesLabel.setText("Charges " + charges);
        }

        void refreshBorder() {
            Color color = IDLE;
            if (this == selected) {
                color = SELECTED;
            } else if (canAct) {
                color = CAN_ACT;
            }
            setBorder(BorderFactory.createLineBorder(color, 4));
        }
    }
}