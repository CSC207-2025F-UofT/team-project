package view.meal_generator;

import interface_adapter.meal_generator.GenerateMealViewModel.Ingredient;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Suggests Food Bank ingredients and keeps track of the choices for this meal. */
final class IngredientPicker extends JPanel {
    private final Map<String, Ingredient> available = new LinkedHashMap<>();
    private final Set<String> selectedIds = new LinkedHashSet<>();
    private final JTextField search = new JTextField(18);
    private final JList<Ingredient> results = new JList<>();
    private final JScrollPane resultList = new JScrollPane(results);
    private final JLabel noMatches = new JLabel("No ingredients match your search.");
    private final JPanel dropdown = new JPanel(new BorderLayout());
    private final JPanel cards = new JPanel();
    private final JScrollPane selectedList;
    private final JLabel selectedCount = new JLabel();
    private final JButton clearAll = new JButton("Clear All");

    IngredientPicker() {
        super(new BorderLayout(0, 4));

        JLabel searchLabel = new JLabel("Search ingredients");
        searchLabel.setLabelFor(search);
        search.getAccessibleContext().setAccessibleDescription(
                "Use the arrow keys to navigate results, Enter to select, and Escape to dismiss.");
        results.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        results.setFocusable(false);
        results.getAccessibleContext().setAccessibleName("Matching ingredients");
        DefaultListCellRenderer renderer = new DefaultListCellRenderer();
        renderer.putClientProperty("html.disable", true);
        results.setCellRenderer((list, ingredient, index, selected, focused) ->
                renderer.getListCellRendererComponent(list, ingredient.getLabel(), index, selected, focused));
        resultList.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        resultList.getVerticalScrollBar().setFocusable(false);
        noMatches.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        dropdown.add(resultList, BorderLayout.CENTER);
        dropdown.add(noMatches, BorderLayout.SOUTH);
        dropdown.setVisible(false);

        JPanel searchPanel = new JPanel(new BorderLayout(0, 2));
        searchPanel.add(searchLabel, BorderLayout.NORTH);
        searchPanel.add(search, BorderLayout.CENTER);
        searchPanel.add(dropdown, BorderLayout.SOUTH);

        cards.setLayout(new BoxLayout(cards, BoxLayout.Y_AXIS));
        JPanel selectedArea = new JPanel(new BorderLayout());
        selectedArea.add(cards, BorderLayout.NORTH);
        selectedList = new JScrollPane(selectedArea);
        selectedList.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        selectedList.getAccessibleContext().setAccessibleName("Selected ingredients");

        JPanel selectionTools = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
        selectionTools.add(selectedCount);
        selectionTools.add(clearAll);
        JPanel selectionPanel = new JPanel(new BorderLayout(0, 4));
        selectionPanel.add(selectionTools, BorderLayout.NORTH);
        selectionPanel.add(selectedList, BorderLayout.CENTER);

        add(searchPanel, BorderLayout.NORTH);
        add(selectionPanel, BorderLayout.CENTER);

        clearAll.addActionListener(event -> {
            selectedIds.clear();
            refreshSelection();
            search.requestFocusInWindow();
        });
        wireSearch();
        renderSelection();
    }

    void setIngredients(List<Ingredient> ingredients) {
        available.clear();
        ingredients.forEach(ingredient -> available.putIfAbsent(ingredient.getFoodId(), ingredient));
        selectedIds.retainAll(available.keySet());
        refreshSelection();
    }

    List<String> getSelectedFoodIds() {
        // Keep the catalog order used by the recipe search before the picker.
        return available.keySet().stream()
                .filter(selectedIds::contains)
                .collect(Collectors.toUnmodifiableList());
    }

    private void wireSearch() {
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                updateResults();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                updateResults();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                updateResults();
            }
        });
        search.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                updateResults();
            }

            @Override
            public void focusLost(FocusEvent event) {
                dropdown.setVisible(false);
            }
        });
        search.addActionListener(event -> selectResult(results.getSelectedValue()));
        bindSearchKey("DOWN", "nextIngredient", () -> moveHighlight(1));
        bindSearchKey("UP", "previousIngredient", () -> moveHighlight(-1));
        bindSearchKey("ESCAPE", "dismissIngredients", () -> dropdown.setVisible(false));

        results.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                int index = results.locationToIndex(event.getPoint());
                if (event.getButton() == MouseEvent.BUTTON1 && index >= 0
                        && results.getCellBounds(index, index).contains(event.getPoint())) {
                    selectResult(results.getModel().getElementAt(index));
                }
            }
        });
    }

    private void bindSearchKey(String key, String name, Runnable action) {
        search.getInputMap().put(KeyStroke.getKeyStroke(key), name);
        search.getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                action.run();
            }
        });
    }

    private void updateResults() {
        String query = search.getText().strip().toLowerCase(Locale.ROOT);
        if (query.isEmpty()) {
            dropdown.setVisible(false);
            return;
        }

        Ingredient[] matches = available.values().stream()
                .filter(ingredient -> !selectedIds.contains(ingredient.getFoodId()))
                .filter(ingredient -> ingredient.getName().toLowerCase(Locale.ROOT).contains(query))
                .toArray(Ingredient[]::new);
        results.setListData(matches);
        results.setVisibleRowCount(Math.min(matches.length, 5));
        resultList.setVisible(matches.length > 0);
        noMatches.setVisible(matches.length == 0);
        dropdown.setVisible(true);
        highlight(0);
    }

    private void moveHighlight(int offset) {
        if (!dropdown.isVisible()) {
            updateResults();
            return;
        }
        int last = results.getModel().getSize() - 1;
        highlight(Math.min(last, Math.max(0, results.getSelectedIndex() + offset)));
    }

    private void highlight(int index) {
        results.setSelectedIndex(index);
        results.ensureIndexIsVisible(index);
    }

    private void selectResult(Ingredient ingredient) {
        if (dropdown.isVisible() && ingredient != null && selectedIds.add(ingredient.getFoodId())) {
            search.setText("");
            renderSelection();
        }
    }

    private void refreshSelection() {
        renderSelection();
        if (dropdown.isVisible()) {
            updateResults();
        }
    }

    private void renderSelection() {
        cards.removeAll();
        if (available.isEmpty()) {
            cards.add(new JLabel("Use the Add Food tab to save ingredients to your Food Bank."));
        }
        for (String foodId : selectedIds) {
            Ingredient ingredient = available.get(foodId);
            JLabel label = new JLabel(ingredient.getLabel());
            label.putClientProperty("html.disable", true);
            label.setToolTipText(ingredient.getLabel());
            JButton remove = new JButton("Remove");
            remove.getAccessibleContext().setAccessibleName("Remove " + ingredient.getName());
            remove.addActionListener(event -> {
                selectedIds.remove(foodId);
                refreshSelection();
                search.requestFocusInWindow();
            });
            JPanel card = new JPanel(new BorderLayout(8, 0));
            card.setBorder(BorderFactory.createEtchedBorder());
            card.add(label, BorderLayout.CENTER);
            card.add(remove, BorderLayout.EAST);
            cards.add(card);
        }
        selectedCount.setText(selectedIds.size() + " selected");
        clearAll.setEnabled(!selectedIds.isEmpty());
        selectedList.setVisible(cards.getComponentCount() > 0);
        selectedList.setPreferredSize(new Dimension(460, Math.min(96, cards.getPreferredSize().height + 4)));
        cards.revalidate();
        cards.repaint();
    }
}
