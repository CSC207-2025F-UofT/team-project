
package home.views;

import home.interface_adapter.editDecks.EnterDeckController;
import home.interface_adapter.editDecks.EnterDeckViewModel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class DecksView extends JPanel implements EnterDeckViewModel.Observer {

    private static final Color BACKGROUND = new Color(30, 30, 40);
    private static final Color MONSTER_COLOR = new Color(65, 90, 125);
    private static final Color SPELL_COLOR = new Color(110, 75, 125);
    private static final Color SELECTED = new Color(240, 200, 0);

    private final EnterDeckViewModel viewModel;
    private final EnterDeckController controller;

    private Slot[][] slots;
    private JPanel monsterList;
    private JPanel spellList;
    private JLabel messageLabel;
    private JLabel selectionLabel;
    private String userID;
    private String selectedQuickName;
    private boolean selectedSpell;

    public DecksView(EnterDeckViewModel viewModel,
                     EnterDeckController controller, String userID) {

        this.viewModel = viewModel;
        this.controller = controller;
        this.userID = userID;
        // Load the current deck before building the board.
        controller.execute(userID);

        EnterDeckViewModel.State state = viewModel.getState();

        if (state == null) {
            throw new IllegalStateException(
                    "The deck screen was not initialized by the controller."
            );
        }

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        buildBoard(state.layout);
        buildSidePanel();

        viewModel.addObserver(this);

        render();
    }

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
                    board.add(gap);
                }
            }
        }

        add(board, BorderLayout.CENTER);
    }

    private void buildSidePanel() {
        JPanel sidePanel = new JPanel();
        sidePanel.setLayout(new BoxLayout(sidePanel, BoxLayout.Y_AXIS));
        sidePanel.setBackground(BACKGROUND);
        sidePanel.setPreferredSize(new Dimension(240, 0));

        selectionLabel = new JLabel("No card selected");
        selectionLabel.setForeground(Color.WHITE);

        messageLabel = new JLabel(" ");
        messageLabel.setForeground(Color.YELLOW);

        monsterList = new JPanel();
        monsterList.setLayout(new BoxLayout(monsterList, BoxLayout.Y_AXIS));
        monsterList.setBackground(BACKGROUND);

        spellList = new JPanel();
        spellList.setLayout(new BoxLayout(spellList, BoxLayout.Y_AXIS));
        spellList.setBackground(BACKGROUND);

        sidePanel.add(selectionLabel);
        sidePanel.add(Box.createVerticalStrut(10));
        sidePanel.add(new JLabel("Monsters"));
        sidePanel.add(monsterList);
        sidePanel.add(Box.createVerticalStrut(15));
        sidePanel.add(new JLabel("Spells"));
        sidePanel.add(spellList);
        sidePanel.add(Box.createVerticalStrut(15));
        sidePanel.add(messageLabel);

        // Make the section headings readable.
        for (Component component : sidePanel.getComponents()) {
            if (component instanceof JLabel) {
                ((JLabel) component).setForeground(Color.WHITE);
            }
        }

        add(new JScrollPane(sidePanel), BorderLayout.EAST);
    }

    @Override
    public void onStateChanged(EnterDeckViewModel.State state) {
        if (SwingUtilities.isEventDispatchThread()) {
            render();
        } else {
            SwingUtilities.invokeLater(this::render);
        }
    }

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
            if (card != null) {
                monsterList.add(createCardButton(card, false));
            }
        }

        // Update available spells.
        spellList.removeAll();

        for (EnterDeckViewModel.CardState card : state.spells) {
            if (card != null) {
                spellList.add(createCardButton(card, true));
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

        revalidate();
        repaint();
    }

    private JButton createCardButton(
            EnterDeckViewModel.CardState card,
            boolean isSpell) {

        JButton button = new JButton(
                "<html><b>" + card.name + "</b><br>"
                        + card.stats + "<br>"
                        + card.cost + "</html>"
        );

        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));

        boolean isSelected =
                card.quickName.equals(selectedQuickName)
                        && isSpell == selectedSpell;

        button.setBorder(BorderFactory.createLineBorder(
                isSelected ? SELECTED : Color.GRAY,
                isSelected ? 3 : 1
        ));

        button.addActionListener(e -> {
            selectedQuickName = card.quickName;
            selectedSpell = isSpell;
            render();
        });

        return button;
    }

    private void handleClick(Slot clicked) {
        if (selectedQuickName != null) {
            // Try to place the selected card in this slot.
            controller.addCard(
                    clicked.row,
                    clicked.col,
                    selectedQuickName
            );

            selectedQuickName = null;
        } else {
            // Clicking an occupied slot with no selection removes it.
            EnterDeckViewModel.CardState card =
                    viewModel.getState().slots[clicked.row][clicked.col];

            if (card != null) {
                controller.removeCard(clicked.row, clicked.col);
            }
        }

        render();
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
            setBackground(tile == 'M' ? MONSTER_COLOR : SPELL_COLOR);
            setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    handleClick(Slot.this);
                }
            });
        }

        void show(EnterDeckViewModel.CardState card) {
            removeAll();

            if (card != null) {
                add(new CardView(card), BorderLayout.CENTER);
            } else {
                JLabel label = new JLabel(
                        tile == 'M' ? "Monster" : "Spell",
                        SwingConstants.CENTER
                );
                label.setForeground(Color.WHITE);
                add(label, BorderLayout.CENTER);
            }

            revalidate();
            repaint();
        }
    }

    private static class CardView extends JPanel {
        CardView(EnterDeckViewModel.CardState card) {
            setLayout(new GridLayout(4, 1));
            setBackground(new Color(235, 225, 200));
            setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));

            add(new JLabel(card.name, SwingConstants.CENTER));
            add(new JLabel(card.stats, SwingConstants.CENTER));
            add(new JLabel(card.cost, SwingConstants.CENTER));
            add(new JLabel(card.description, SwingConstants.CENTER));
        }
    }
}
