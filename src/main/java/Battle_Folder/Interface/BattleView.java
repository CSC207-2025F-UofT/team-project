package Battle_Folder.Interface;

import Battle_Folder.InterfaceAdapter.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Battlefield screen with a board that has gaps in it.
 * Click a card to select it, click an empty slot to teleport it there.
 * Highlight colors show card state.
 */
public class BattleView extends JPanel implements BattleObserver {

    static final Color CAN_ACT = new Color(60, 180, 75);
    static final Color SELECTED = new Color(240, 200, 0);
    static final Color IDLE = new Color(90, 90, 90);

    private final BattleViewModel viewModel;
    private BattleController controller;
    private String[] creaturesB;
    private String[] creaturesR;
    private String[] spellsB;
    private String[] spellsR;
    private final JLabel blueMana = new JLabel("", SwingConstants.CENTER);
    private final JLabel redMana = new JLabel("", SwingConstants.CENTER);

    // null where the layout has no slot
    private Slot[][] slots;
    private Slot selected;

    public BattleView(BattleViewModel viewModel, BattleController controller,
                      String[] creaturesB, String[] creaturesR, String[] spellsB, String[] spellsR) {
        this.viewModel = viewModel;
        this.controller = controller;
        this.creaturesB = creaturesB;
        this.creaturesR = creaturesR;
        this.spellsB = spellsB;
        this.spellsR = spellsR;
        controller.start(creaturesB, spellsB, creaturesR, spellsR);

        String[] layout = viewModel.getState().layout;
        int rows = layout.length;
        int cols = layout[0].length();
        slots = new Slot[rows][cols];

        setLayout(new GridLayout(rows, cols, 10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(new Color(30, 30, 40));
        JButton endTurn = new JButton("End Turn");
        endTurn.addActionListener(e -> controller.endTurn());

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                char tile = layout[r].charAt(c);
                if (tile == 'L' || tile == 'O' || tile == 'Y') {
                    slots[r][c] = new Slot(r, c, tile);
                    add(slots[r][c]);
                } else if (tile == 'B') {
                    blueMana.setForeground(Color.WHITE);
                    add(blueMana);
                } else if (tile == 'R') {
                    redMana.setForeground(Color.WHITE);
                    add(redMana);

                } else if (tile == 'E') {
                    this.add(endTurn);
                } else {
                    JPanel gap = new JPanel();
                    gap.setOpaque(false);
                    gap.setName("gap");
                    add(gap);
                }
            }
        }

        viewModel.addObserver(this);


        render();
    }


    @Override
    public void onStateChanged(BattleViewModel.State state) {
        render();
    }

    private void handleClick(Slot clicked) {
        boolean hasCard = viewModel.getState().cards[clicked.row][clicked.col] != null;
        if (hasCard && controller.inAction()) {
            controller.buyAbility(clicked.row, clicked.col);

        }
        if(selected != null && controller.inBattle()){
            controller.attack(selected.row, selected.col, clicked.row, clicked.col);
            selected = null;
            render();
        }

        else if (hasCard) {
            selected = clicked;
            render();
        }


        if (selected != null && controller.inPrep()) {
            controller.moveCard(selected.row, selected.col, clicked.row, clicked.col);
        }

    }

    /** Redraws everything from the view model. */
    private void render() {
        BattleViewModel.State state = viewModel.getState();
        if (selected != null && state.cards[selected.row][selected.col] == null) {
            selected = null; // the selected card has moved away
        }
        blueMana.setText(state.blueMana);
        redMana.setText(state.redMana);
        for (Slot[] row : slots) {
            for (Slot slot : row) {
                if (slot != null) {
                    slot.show(state.cards[slot.row][slot.col]);
                }
            }
        }
    }

    private class Slot extends JPanel {
        private final int row;
        private final int col;
        private final char tile;

        Slot(int row, int col, char tile) {
            this.row = row;
            this.col = col;
            this.tile = tile;
            setLayout(new BorderLayout());
            setBackground(new Color(45, 45, 60));
            setBorder(BorderFactory.createLineBorder(new Color(70, 70, 90)));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    handleClick(Slot.this);
                }
            });
        }

        void show(BattleViewModel.CardState card) {
            removeAll();
            if (tile == 'O') {
                add(new DeckView("Opponent Deck"), BorderLayout.CENTER);
            } else if (tile == 'Y') {
                add(new DeckView("Your Deck"), BorderLayout.CENTER);
            } else if (card != null) {
                Color border = this == selected ? SELECTED : card.ready ? CAN_ACT : IDLE;
                add(new CardView(card, border), BorderLayout.CENTER);
            }
            revalidate();
            repaint();
        }
    }

    /** Visual for a deck. */
    private static class DeckView extends JPanel {
        DeckView(String name) {
            setLayout(new GridLayout(3, 1));
            setBackground(new Color(12, 67, 67));
            add(new JLabel(name, SwingConstants.CENTER));
        }
    }

    /** Visual for one card, in a hand or on the board. */
    private static class CardView extends JPanel {
        CardView(BattleViewModel.CardState card, Color border) {
            setLayout(new GridLayout(4, 1));
            setBackground(new Color(235, 225, 200));
            setBorder(BorderFactory.createLineBorder(border, 4));
            add(new JLabel(card.name, SwingConstants.CENTER));
            add(new JLabel(card.detail, SwingConstants.CENTER));
            add(new JLabel(card.hp, SwingConstants.CENTER));
            add(new JLabel(card.atk, SwingConstants.CENTER));
        }
    }
}