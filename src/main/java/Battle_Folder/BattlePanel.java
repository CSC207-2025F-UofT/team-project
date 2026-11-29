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
            "LLLLL",
            ".....",
            "O.L.Y",
            ".....",
            ".LLL.",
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

    // null where the layout has a gap
    private final Slot[][] slots = new Slot[ROWS][COLS];
    private DeckView selected;

    public BattlePanel() {
        setLayout(new GridLayout(ROWS, COLS, 10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(new Color(30, 30, 40));


        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (LAYOUT[r].charAt(c) == 'L') {
                    slots[r][c] = new Slot();
                    add(slots[r][c]);
                } else if (LAYOUT[r].charAt(c) == 'O'){
                    slots[r][c] = new Slot();
                    add(slots[r][c]);
                    placeDeck("Opponent Deck", r, c);
                } else if (LAYOUT[r].charAt(c) == 'Y') {
                    slots[r][c] = new Slot();
                    add(slots[r][c]);
                    placeDeck("Your Deck", r, c);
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
        if (slots[row][col] == null) {
            throw new IllegalArgumentException("Row " + row + ", col " + col + " is a gap");
        }
        else if(row == 12 || row == 0){
            slots[row][col].setCard(new HandView(name, hp, atk, cost));
        }
        else{
            if (prepTurn.getMana() <= cost){
                slots[row][col].setCard(new CardView(name, hp, atk, canAct));
            }
        }
        slots[row][col].setCard(new CardView(name, hp, atk, canAct));
    }
    private void placeDeck(String name, int row, int col){
        slots[row][col].setCard(new DeckView(name));
    }

    private void select(DeckView card) {
        if (selected != null) {
            selected.refreshBorder();
        }
        selected = card;
        card.refreshBorder();
    }

    private void moveSelectedTo(Slot target) {
        if (selected == null || target.getCard() != null) {
            return;
        }
        if (selected.isMovable()){
            Slot from = (Slot) selected.getParent();
            from.clearCard();
            target.setCard(selected);
            DeckView moved = selected;
            selected.lockMoveable();
            selected = null;
            moved.refreshBorder();

    }}

    private class Slot extends JPanel {
        private DeckView card;

        Slot() {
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

        CardView getCard() {
            return (CardView) card;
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
        private void refreshBorder(){}
        public void lockMoveable(){
            isMovable = !(isMovable);

        }
        public boolean isMovable(){return isMovable;}
    }

    private class HandView extends DeckView{
        private boolean canPlace;
        private final int costToPlace;


        HandView(String name, int hp, int atk, int costToPlace){
            super(name);
            lockMoveable();
            this.canPlace = false;
            this.costToPlace = costToPlace;
            setLayout(new GridLayout(3, 1));
            setBackground(new Color(235, 225, 200));
            add(new JLabel(name, SwingConstants.CENTER));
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

        public void updateCanPlace(PrepTurn prepTurn){
            this.canPlace = costToPlace <= prepTurn.getMana();
        }

        private void refreshBorder() {
            Color color = IDLE;
            if (this == selected) {
                color = SELECTED;
            } else if (canPlace) {
                color = CAN_ACT;
            }
            setBorder(BorderFactory.createLineBorder(color, 4));
        }
    }

    private class CardView extends DeckView {
        private final boolean canAct;

        CardView(String name, int hp, int atk, boolean canAct) {
            super(name);
            this.canAct = canAct;
            setLayout(new GridLayout(3, 1));
            setBackground(new Color(235, 225, 200));
            add(new JLabel(name, SwingConstants.CENTER));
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

        private void refreshBorder() {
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