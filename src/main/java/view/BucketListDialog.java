package view;

import interface_adapter.bucket_list.BucketListController;
import use_case.bucket_list.BucketListEntry;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

/** Shows the active user's saved dishes and their original save dates. */
public class BucketListDialog extends JDialog {
    public BucketListDialog(Window owner, String userId, BucketListController controller,
                            Map<String, String> countries, List<BucketListEntry> items, Runnable onChange) {
        super(owner, "My Bucket List", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        add(createList(userId, controller, countries, items, onChange));
        pack();
        setLocationRelativeTo(owner);
    }

    static JScrollPane createList(String userId, BucketListController controller, Map<String, String> countries,
                                  List<BucketListEntry> items, Runnable onChange) {
        JPanel rows = new JPanel(new GridLayout(0, 1, 0, 8));
        for (BucketListEntry item : items) {
            JPanel row = new JPanel(new BorderLayout(0, 3));
            String country = countries.getOrDefault(item.dish.countryCode, item.dish.countryCode);
            DishCardPanel card = new DishCardPanel(item.dish, country, true, saved -> {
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

    private static void showEmptyStateIfNeeded(JPanel rows) {
        if (rows.getComponentCount() == 0) {
            rows.add(new JLabel("Your bucket list is empty."));
        }
    }
}
