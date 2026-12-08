package view;

import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JPanel;

import interface_adapter.item.ItemController;
import interface_adapter.item.ItemRow;
import interface_adapter.item.PickupViewModel;

/**
 * A "Pick up" button for each item that can still be picked up today at
 * the building the player is in. Once an item is taken, its button goes.
 *
 * It is its own little panel because two screens need it: the game
 * screen (with the map) and the location screen. Each screen gets its
 * own PickupPanel, and both listen to the same PickupViewModel.
 */
public final class PickupPanel extends JPanel implements PropertyChangeListener {

    private final PickupViewModel pickupViewModel;
    private ItemController itemController;

    public PickupPanel(PickupViewModel pickupViewModel) {
        this.pickupViewModel = pickupViewModel;
        pickupViewModel.addPropertyChangeListener(this);

        // No gaps of its own, so an empty panel takes up no room at all.
        setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        setOpaque(false);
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

    /** Throws the old buttons away and makes one for each item that is here now. */
    private void redraw() {
        removeAll();
        for (ItemRow item : pickupViewModel.getState()) {
            add(makePickupButton(item));
            add(Box.createHorizontalStrut(Theme.GAP));
        }

        // Swing needs to be told that the panel's contents changed.
        revalidate();
        repaint();
    }

    private JButton makePickupButton(final ItemRow item) {
        JButton button = Theme.button("Pick up " + item.name());
        button.setToolTipText(item.description());
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                if (itemController != null) {
                    itemController.collect(item.id());
                }
            }
        });
        return button;
    }
}
