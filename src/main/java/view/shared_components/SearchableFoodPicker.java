package view.shared_components;

import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import java.util.Locale;

/**
 * Displays a searchable list of food choices for single selection.
 * Matching uses each item's display text without changing the source list.
 *
 * @param <T> type of food choice shown in the list
 */
public final class SearchableFoodPicker<T> extends JPanel {
    private final List<T> foods;
    private final JTextField search = new JTextField();
    private final DefaultListModel<T> matches = new DefaultListModel<>();
    private final JList<T> results = new JList<>(matches);

    public SearchableFoodPicker(List<T> foods) {
        super(new BorderLayout(0, 6));
        this.foods = List.copyOf(foods);

        search.setToolTipText("Type a food name, then select a match below.");
        results.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(results);
        scroll.setPreferredSize(new Dimension(300, 100));

        add(search, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent event) { filter(); }
            public void removeUpdate(DocumentEvent event) { filter(); }
            public void changedUpdate(DocumentEvent event) { filter(); }
        });
        filter();
    }

    /** Returns the selected choice, or null when no match is selected. */
    public T getSelectedFood() {
        return results.getSelectedValue();
    }

    private void filter() {
        String query = search.getText().strip().toLowerCase(Locale.ROOT);
        results.clearSelection();
        matches.clear();
        for (T food : foods) {
            if (food.toString().toLowerCase(Locale.ROOT).contains(query)) {
                matches.addElement(food);
            }
        }
    }
}
