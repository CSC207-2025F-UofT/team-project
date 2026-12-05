package view;

import interface_adapter.bucket_list.BucketListController;
import interface_adapter.bucket_list.SavedDish;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/** Shows the active user's saved dishes and their original save dates. */
public class BucketListDialog extends JDialog {
    /**
     * Builds the active user's saved-dish dialog and wires removal notifications.
     *
     * @param owner window that owns the dialog
     * @param userId stable ID of the passport owner
     * @param controller controller for bucket-list operations
     * @param countries country code lookup used by the view
     * @param items saved recipes with their original save dates
     * @param onChange callback to refresh the calling view after a removal
     */
    public BucketListDialog(
            Window owner,
            String userId,
            BucketListController controller,
            Map<String, String> countries,
            List<SavedDish> items,
            Runnable onChange) {
        super(owner, "My Bucket List", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        add(createList(userId, controller, countries, items, onChange));
        pack();
        setLocationRelativeTo(owner);
    }

    /**
     * Builds dated rows whose stars remove dishes from the saved list.
     *
     * @param userId stable ID of the passport owner
     * @param controller controller for bucket-list operations
     * @param countries country code lookup used by the view
     * @param items saved recipes with their original save dates
     * @param onChange callback to refresh the calling view after a removal
     * @return the scrollable list of saved dishes
     */
    static JScrollPane createList(
            String userId,
            BucketListController controller,
            Map<String, String> countries,
            List<SavedDish> items,
            Runnable onChange) {
        JPanel rows = new JPanel(new GridLayout(0, 1, 0, 8));
        for (SavedDish item : items) {
            JPanel row = new JPanel(new BorderLayout(0, 3));
            String country = countries.getOrDefault(item.dish.countryCode, item.dish.countryCode);
            DishCardPanel card =
                    new DishCardPanel(
                            item.dish,
                            country,
                            true,
                            saved -> {
                                controller.setSaved(userId, item.dish, saved);
                                rows.remove(row);
                                showEmptyStateIfNeeded(rows);
                                rows.revalidate();
                                rows.repaint();
                                onChange.run();
                            });
            row.add(card, BorderLayout.CENTER);
            row.add(new JLabel("Saved on " + item.addedOn), BorderLayout.SOUTH);
            rows.add(row);
        }
        showEmptyStateIfNeeded(rows);
        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        content.add(rows, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(content);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        scroll.setPreferredSize(new Dimension(320, 460));
        return scroll;
    }

    /**
     * Adds an empty-list message when the final saved row has been removed.
     *
     * @param rows container holding the saved-dish rows
     */
    private static void showEmptyStateIfNeeded(JPanel rows) {
        if (rows.getComponentCount() == 0) {
            rows.add(new JLabel("Your bucket list is empty."));
        }
    }
}
