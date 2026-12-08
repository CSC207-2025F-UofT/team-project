
package home.views;

import home.interface_adapter.editDecks.EnterDeckController;
import home.interface_adapter.editDecks.EnterDeckViewModel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class DecksView extends JPanel implements EnterDeckViewModel.Observer {

    private static final Color BACKGROUND = new Color(30, 30, 40);
    private static final Color SLOT_COLOR = new Color(45, 45, 60);
    private static final Color SLOT_BORDER = new Color(70, 70, 90);
    private static final Color CARD_COLOR = new Color(235, 225, 200);
    private static final Color SELECTED = new Color(240, 200, 0);
    private static final Color IDLE = new Color(90, 90, 90);

    private final EnterDeckViewModel viewModel;
    private final EnterDeckController controller;

    private Slot[][] slots;
    private JPanel monsterList;
    private JPanel spellList;
    private JLabel messageLabel;
    private JLabel selectionLabel;
    private JButton saveButton;

    private String userID;
    private String selectedQuickName;
    private boolean selectedSpell;

    public DecksView(EnterDeckViewModel viewModel,
                     EnterDeckController controller, String userID) {

        this.viewModel = viewModel;
        this.controller = controller;
        this.userID = userID;

        controller.execute(userID);

        EnterDeckViewModel.State state = viewModel.getState();

        if (state == null) {
            throw new IllegalStateException(
                    "The deck screen was not initialized by the controller."
            );
        }

        setLayout(new BorderLayout(10, 10));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        buildBoard(state.layout);
        buildSidePanel();

        viewModel.addObserver(this);

        render();
    }

    /**
     * Builds the deck board using the layout from the view model.
     */
    private void buildBoard(String[] layout) {
        int rows = layout.length;
        int cols = layout[0].length();

        slots = new Slot[rows][cols];

        JPanel board = new JPanel(new GridLayout(rows, cols, 10, 10));
        board.setBackground(BACKGROUND);

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {

                char tile = layout[r].charAt(c);

                if (tile == 'M' || tile == 'S') {
                    slots[r][c] = new Slot(r, c, tile);
                    board.add(slots[r][c]);
                } else {
                    JPanel gap = new JPanel();
                    gap.setOpaque(false);
                    gap.setName("gap");
                    board.add(gap);
                }
            }
        }

        add(board, BorderLayout.CENTER);
    }

    /**
     * Builds the monster panel, spell panel and bottom controls.
     */
    private void buildSidePanel() {

        monsterList = new JPanel();
        monsterList.setLayout(
                new BoxLayout(monsterList, BoxLayout.Y_AXIS)
        );
        monsterList.setBackground(BACKGROUND);

        spellList = new JPanel();
        spellList.setLayout(
                new BoxLayout(spellList, BoxLayout.Y_AXIS)
        );
        spellList.setBackground(BACKGROUND);

        // Monsters on the left.
        add(createLibraryPanel("Monsters", monsterList),
                BorderLayout.WEST);

        // Spells on the right.
        add(createLibraryPanel("Spells", spellList),
                BorderLayout.EAST);

        // Selection, feedback and save button.
        JPanel feedbackPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        feedbackPanel.setBackground(BACKGROUND);

        selectionLabel = new JLabel(
                "No card selected", SwingConstants.CENTER
        );
        selectionLabel.setForeground(SELECTED);

        messageLabel = new JLabel(" ", SwingConstants.CENTER);
        messageLabel.setForeground(Color.WHITE);

        saveButton = new JButton("Save Deck");
        saveButton.setBackground(CARD_COLOR);
        saveButton.setForeground(Color.BLACK);
        saveButton.setFocusPainted(false);
        saveButton.setOpaque(true);
        saveButton.setContentAreaFilled(false);
        saveButton.setEnabled(false);
        saveButton.setPreferredSize(new Dimension(200, 40));

        saveButton.addActionListener(e -> {
            if (isDeckFull()) {
                controller.saveDeck(userID);
            }
        });

        JPanel savePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        savePanel.setBackground(BACKGROUND);
        savePanel.add(saveButton);

        feedbackPanel.add(selectionLabel);
        feedbackPanel.add(messageLabel);
        feedbackPanel.add(savePanel);

        add(feedbackPanel, BorderLayout.SOUTH);
    }

    /**
     * Creates a scrollable library of available cards.
     */
    private JPanel createLibraryPanel(String title, JPanel cardList) {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND);
        panel.setPreferredSize(new Dimension(220, 0));

        JLabel heading = new JLabel(title, SwingConstants.CENTER);
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("SansSerif", Font.BOLD, 16));

        JScrollPane scroll = new JScrollPane(cardList);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(BACKGROUND);

        scroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scroll.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    @Override
    public void onStateChanged(EnterDeckViewModel.State state) {
        if (SwingUtilities.isEventDispatchThread()) {
            render();
        } else {
            SwingUtilities.invokeLater(this::render);
        }
    }

    /**
     * Checks whether a card is already placed in the deck.
     */
    private boolean isInDeck(String quickName) {
        EnterDeckViewModel.State state = viewModel.getState();

        for (EnterDeckViewModel.CardState[] row : state.slots) {
            for (EnterDeckViewModel.CardState card : row) {
                if (card != null && card.quickName.equals(quickName)) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Checks whether every monster and spell slot is occupied.
     * Gaps in the board are ignored.
     */
    private boolean isDeckFull() {
        EnterDeckViewModel.State state = viewModel.getState();

        for (int r = 0; r < state.layout.length; r++) {
            for (int c = 0; c < state.layout[r].length(); c++) {

                char tile = state.layout[r].charAt(c);

                if (tile == 'M' || tile == 'S') {
                    if (state.slots[r][c] == null) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    /**
     * Redraws everything from the view model.
     */
    private void render() {
        EnterDeckViewModel.State state = viewModel.getState();

        if (state == null) {
            return;
        }

        // Update the board.
        for (Slot[] row : slots) {
            for (Slot slot : row) {
                if (slot != null) {
                    slot.show(state.slots[slot.row][slot.col]);
                }
            }
        }

        // Update available monsters.
        monsterList.removeAll();

        for (EnterDeckViewModel.CardState card : state.monsters) {
            if (card != null && !isInDeck(card.quickName)) {
                monsterList.add(createCardButton(card, false));
                monsterList.add(Box.createVerticalStrut(5));
            }
        }

        // Update available spells.
        spellList.removeAll();

        for (EnterDeckViewModel.CardState card : state.spells) {
            if (card != null && !isInDeck(card.quickName)) {
                spellList.add(createCardButton(card, true));
                spellList.add(Box.createVerticalStrut(5));
            }
        }

        selectionLabel.setText(
                selectedQuickName == null
                        ? "No card selected"
                        : "Selected: " + selectedQuickName
        );

        messageLabel.setText(
                state.message == null || state.message.isEmpty()
                        ? " "
                        : state.message
        );

        // Only allow saving when the deck is full.
        boolean full = isDeckFull();

        saveButton.setEnabled(full);

        if (full) {
            saveButton.setBackground(CARD_COLOR);
            saveButton.setBorder(
                    BorderFactory.createLineBorder(SELECTED, 3)
            );
            saveButton.setToolTipText("Save deck and return home");
        } else {
            saveButton.setBackground(SLOT_COLOR);
            saveButton.setBorder(
                    BorderFactory.createLineBorder(SLOT_BORDER, 3)
            );
            saveButton.setToolTipText("Fill every slot before saving");
        }

        monsterList.revalidate();
        spellList.revalidate();

        revalidate();
        repaint();
    }

    /**
     * Creates a selectable card in either card library.
     */
    private JButton createCardButton(
            EnterDeckViewModel.CardState card,
            boolean isSpell) {

        JButton button = new JButton(
                "<html><center>" + card.name + "<br>"
                        + card.stats + "<br>"
                        + card.cost + "</center></html>"
        );

        button.setBackground(CARD_COLOR);
        button.setForeground(Color.BLACK);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setFocusPainted(false);

        button.setHorizontalAlignment(SwingConstants.CENTER);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.setPreferredSize(new Dimension(200, 85));
        button.setMinimumSize(new Dimension(0, 85));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 85));

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.setToolTipText(card.description);

        boolean isSelected =
                card.quickName.equals(selectedQuickName)
                        && isSpell == selectedSpell;

        button.setBorder(BorderFactory.createLineBorder(
                isSelected ? SELECTED : IDLE, 4
        ));

        button.addActionListener(e -> {
            selectedQuickName = card.quickName;
            selectedSpell = isSpell;
            render();
        });

        return button;
    }

    /**
     * Places a selected card or removes an existing card.
     */
    private void handleClick(Slot clicked) {
        if (selectedQuickName != null) {

            controller.addCard(
                    clicked.row,
                    clicked.col,
                    selectedQuickName
            );

            selectedQuickName = null;

        } else {

            EnterDeckViewModel.CardState card =
                    viewModel.getState().slots[clicked.row][clicked.col];

            if (card != null) {
                controller.removeCard(clicked.row, clicked.col);
            }
        }

        render();
    }

    /**
     * Visual representation of a slot on the deck board.
     */
    private class Slot extends JPanel {

        private final int row;
        private final int col;
        private final char tile;

        private final MouseAdapter clickListener = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleClick(Slot.this);
            }
        };

        Slot(int row, int col, char tile) {
            this.row = row;
            this.col = col;
            this.tile = tile;

            setLayout(new BorderLayout());
            setBackground(SLOT_COLOR);
            setBorder(BorderFactory.createLineBorder(SLOT_BORDER));

            setCursor(
                    Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            );

            addMouseListener(clickListener);
        }

        void show(EnterDeckViewModel.CardState card) {
            removeAll();

            if (card != null) {

                CardView cardView = new CardView(card);
                cardView.addMouseListener(clickListener);

                for (Component component : cardView.getComponents()) {
                    component.addMouseListener(clickListener);
                }

                add(cardView, BorderLayout.CENTER);

            } else {

                JLabel label = new JLabel(
                        tile == 'M' ? "Monster" : "Spell",
                        SwingConstants.CENTER
                );

                label.setForeground(new Color(150, 150, 165));
                label.addMouseListener(clickListener);

                add(label, BorderLayout.CENTER);
            }

            revalidate();
            repaint();
        }
    }

    /**
     * Visual representation of a card placed on the board.
     */
    private static class CardView extends JPanel {

        CardView(EnterDeckViewModel.CardState card) {
            setLayout(new GridLayout(4, 1));
            setBackground(CARD_COLOR);
            setBorder(BorderFactory.createLineBorder(IDLE, 4));

            add(createLabel(card.name));
            add(createLabel(card.stats));
            add(createLabel(card.cost));
            add(createLabel(card.description));

            setToolTipText(card.description);
        }

        private JLabel createLabel(String text) {
            JLabel label = new JLabel(text, SwingConstants.CENTER);
            label.setForeground(Color.BLACK);
            return label;
        }
    }
}
