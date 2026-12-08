package view;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import interface_adapter.item.InventoryState;
import interface_adapter.item.InventoryViewModel;
import interface_adapter.item.ItemController;
import interface_adapter.item.ItemRow;

/**
 * What the player is carrying, in the order it was picked up. An item
 * that can be used gets a "Use" button. An item that works on its own
 * (the Cheat Sheet helps during the midterm) is only named, so there is
 * no button that does nothing.
 *
 * Two screens show it (the game screen and the location screen). Each
 * gets its own InventoryPanel, and both listen to the same
 * InventoryViewModel.
 */
public final class InventoryPanel extends JPanel implements PropertyChangeListener {

    /** The pale tint behind an item that has no button. */
    private static final Color ITEM_CHIP_COLOR = new Color(231, 237, 247);

    private final InventoryViewModel inventoryViewModel;
    private ItemController itemController;

    public InventoryPanel(InventoryViewModel inventoryViewModel) {
        this.inventoryViewModel = inventoryViewModel;
        inventoryViewModel.addPropertyChangeListener(this);

        setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        setBackground(Theme.CARD);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(8, 6, 8, 6)));
        redraw();
    }

    /** Given by AppBuilder once the item use cases have been built. */
    public void setItemController(ItemController itemController) {
        this.itemController = itemController;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        redraw();
    }

    /** Throws the old contents away and draws what the player is carrying now. */
    private void redraw() {
        InventoryState state = inventoryViewModel.getState();

        removeAll();
        JLabel title = Theme.label("Inventory " + state.items().size() + "/" + state.capacity());
        title.setFont(Theme.BOLD_FONT);
        add(title);
        if (state.items().isEmpty()) {
            add(Theme.note("Empty. Look around the buildings for things to pick up."));
        }
        for (ItemRow item : state.items()) {
            if (item.usable()) {
                add(makeUseButton(item));
            } else {
                Chip chip = new Chip(item.name(), ITEM_CHIP_COLOR, Theme.NAVY);
                chip.setToolTipText(item.description());
                add(chip);
            }
        }
        add(Theme.note(state.message()));

        // Swing needs to be told that the panel's contents changed.
        revalidate();
        repaint();
    }

    private JButton makeUseButton(final ItemRow item) {
        JButton button = Theme.button("Use " + item.name());
        button.setToolTipText(item.description());
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                if (itemController != null) {
                    itemController.use(item.id());
                }
            }
        });
        return button;
    }
}
