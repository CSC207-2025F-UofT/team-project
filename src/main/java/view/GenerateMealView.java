package view;

import interface_adapter.generate_meal.GenerateMealController;
import interface_adapter.generate_meal.GenerateMealViewModel;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;

/** Collects recipe preferences and displays generated ingredient portions in Swing. */
public final class GenerateMealView extends JPanel {
    private final GenerateMealController controller;
    private final GenerateMealViewModel viewModel;

    // Report the height of the wrapped rows to the scroll pane.
    private final JPanel choices = new JPanel() {
        @Override
        public Dimension getPreferredSize() {
            Dimension size = super.getPreferredSize();
            int width = getParent() == null ? 0 : getParent().getWidth();
            if (width <= 0) {
                return size;
            }

            int rows = 1;
            int used = 12;
            int rowHeight = 0;
            for (java.awt.Component item : getComponents()) {
                if (!item.isVisible()) {
                    continue;
                }
                Dimension itemSize = item.getPreferredSize();
                if (used > 12 && used + itemSize.width + 12 > width) {
                    rows++;
                    used = 12;
                }
                used += itemSize.width + 12;
                rowHeight = Math.max(rowHeight, itemSize.height);
            }
            return new Dimension(width, rows * (rowHeight + 4) + 4);
        }
    };

    private final Map<JCheckBox, String> ingredients = new LinkedHashMap<>();
    private final JLabel emptyCatalog = new JLabel();
    private final JTextField ingredientSearch = new JTextField(18);
    private final JLabel selectedCount = new JLabel("0 selected");
    private final JTextField calorieTarget = new JTextField(8);
    private final JButton generate = new JButton("Generate meal");
    // The worker and request number are read and updated on the EDT.
    private SwingWorker<Void, Void> activeSearch;
    private long searchRequest;

    private final JLabel recipeTitle = new JLabel();
    private final JLabel status = new JLabel(" ");
    private final JLabel missingIngredients = new JLabel();
    private final JTabbedPane recipeTabs = new JTabbedPane();
    private final JTextArea cookingInstructions = new JTextArea(5, 40);
    private final JScrollPane instructionsPane = new JScrollPane(cookingInstructions);
    private boolean rebuildingTabs;

    private final TitledBorder resultBorder =
            BorderFactory.createTitledBorder("Generated portions");
    private final DefaultTableModel portions = new DefaultTableModel(
            new String[]{"Ingredient", "Amount", "Calories (kcal)", "Protein (g)", "Carbs (g)", "Fat (g)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JScrollPane resultList;

    public GenerateMealView(GenerateMealController controller, GenerateMealViewModel viewModel) {
        super(new BorderLayout(0, 12));
        this.controller = controller;
        this.viewModel = viewModel;
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        choices.setLayout(new FlowLayout(FlowLayout.LEADING, 12, 4));
        JScrollPane ingredientList = new JScrollPane(choices);
        ingredientList.setPreferredSize(new Dimension(460, 100));
        ingredientList.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        JLabel targetLabel = new JLabel("Target calories (kcal)");
        targetLabel.setLabelFor(calorieTarget);
        generate.addActionListener(event -> generate());
        calorieTarget.addActionListener(event -> generate.doClick(0));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
        controls.add(targetLabel);
        controls.add(calorieTarget);
        controls.add(generate);

        JPanel inputs = new JPanel(new BorderLayout(0, 12));
        inputs.setBorder(BorderFactory.createTitledBorder("Ingredients"));
        inputs.add(ingredientList, BorderLayout.CENTER);
        inputs.add(controls, BorderLayout.SOUTH);

        JLabel searchLabel = new JLabel("Search ingredients");
        searchLabel.setLabelFor(ingredientSearch);
        JPanel ingredientTools = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
        ingredientTools.add(searchLabel);
        ingredientTools.add(ingredientSearch);
        ingredientTools.add(selectedCount);
        inputs.add(ingredientTools, BorderLayout.NORTH);

        // Listen to document changes so typing, pasting, and clearing all update the filter.
        ingredientSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                updateIngredientTools();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                updateIngredientTools();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                updateIngredientTools();
            }
        });

        JTable results = new JTable(portions);
        results.setFillsViewportHeight(true);
        results.setPreferredScrollableViewportSize(new Dimension(460, 140));
        results.getColumnModel().getColumn(0).setPreferredWidth(220);

        resultList = new JScrollPane(results);
        resultList.setBorder(resultBorder);
        // Keep the table hidden until there are recipe rows to display.
        resultList.setVisible(false);

        cookingInstructions.setEditable(false);
        cookingInstructions.setLineWrap(true);
        cookingInstructions.setWrapStyleWord(true);
        instructionsPane.setBorder(BorderFactory.createTitledBorder("Cooking steps (original recipe)"));
        instructionsPane.setVisible(false);

        recipeTitle.setFont(recipeTitle.getFont().deriveFont(Font.BOLD));
        missingIngredients.setOpaque(true);
        missingIngredients.setBackground(new Color(255, 248, 220));
        missingIngredients.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        recipeTitle.setVisible(false);
        missingIngredients.setVisible(false);

        recipeTabs.setVisible(false);
        recipeTabs.addChangeListener(event -> {
            if (!rebuildingTabs) {
                int selected = recipeTabs.getSelectedIndex();
                renderRecipe(selected < 0 ? null : viewModel.getRecipes().get(selected));
            }
        });

        JPanel resultHeader = new JPanel();
        resultHeader.setLayout(new BoxLayout(resultHeader, BoxLayout.Y_AXIS));
        resultHeader.add(recipeTabs);
        resultHeader.add(recipeTitle);
        resultHeader.add(status);
        resultHeader.add(missingIngredients);

        JPanel resultPanel = new JPanel(new BorderLayout(0, 8));
        resultPanel.add(resultHeader, BorderLayout.NORTH);
        resultPanel.add(resultList, BorderLayout.CENTER);
        resultPanel.add(instructionsPane, BorderLayout.SOUTH);

        add(inputs, BorderLayout.NORTH);
        add(resultPanel, BorderLayout.CENTER);
        viewModel.addResultListener(event -> {
            List<GenerateMealViewModel.Recipe> recipes = viewModel.getRecipes();
            rebuildRecipeTabs(recipes);
            showStatus(recipes.isEmpty() ? viewModel.getSearchMessage() : "Select a recipe.");
        });
        refreshIngredients();
    }

    @Override
    public void removeNotify() {
        searchRequest++;
        if (activeSearch != null) {
            SwingWorker<Void, Void> worker = activeSearch;
            activeSearch = null;
            worker.cancel(true);
            showStatus("Recipe search cancelled.");
            generate.setEnabled(true);
        }
        super.removeNotify();
    }

    // Preserve checked ingredients by food ID when rebuilding the list.
    public void refreshIngredients() {
        controller.loadIngredients();
        Set<String> selectedIds = new HashSet<>();
        ingredients.forEach((checkbox, foodId) -> {
            if (checkbox.isSelected()) {
                selectedIds.add(foodId);
            }
        });

        choices.removeAll();
        ingredients.clear();
        // Keep the label available for both an empty Food Bank and a search with no matches.
        choices.add(emptyCatalog);
        for (GenerateMealViewModel.Ingredient ingredient : viewModel.getIngredients()) {
            String foodId = ingredient.getFoodId();
            JCheckBox checkbox = new JCheckBox(ingredient.getLabel(), selectedIds.contains(foodId));
            checkbox.addItemListener(event -> updateIngredientTools());
            ingredients.put(checkbox, foodId);
            choices.add(checkbox);
        }
        updateIngredientTools();
    }

    private void updateIngredientTools() {
        String query = ingredientSearch.getText().strip().toLowerCase(Locale.ROOT);
        int selected = 0;
        int matches = 0;

        // Filtering changes visibility only. Hidden selections still count toward the meal.
        for (JCheckBox checkbox : ingredients.keySet()) {
            boolean match = checkbox.getText().toLowerCase(Locale.ROOT).contains(query);
            checkbox.setVisible(match);
            if (match) {
                matches++;
            }
            if (checkbox.isSelected()) {
                selected++;
            }
        }

        emptyCatalog.setText(ingredients.isEmpty()
                ? "Use the Add Food tab to save ingredients to your Food Bank."
                : "No ingredients match your search.");
        emptyCatalog.setVisible(matches == 0);
        selectedCount.setText(selected + " selected");
        choices.revalidate();
        choices.repaint();
    }

    private void generate() {
        long request = ++searchRequest;
        // Validate the request before clearing the previous result or starting a search.
        double target;
        try {
            target = Double.parseDouble(calorieTarget.getText().strip());
            if (!Double.isFinite(target) || target <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException exception) {
            status.setText("Enter a positive calorie target.");
            status.setToolTipText(null);
            return;
        }

        List<String> selectedFoodIds = new ArrayList<>();
        ingredients.forEach((checkbox, foodId) -> {
            if (checkbox.isSelected()) {
                selectedFoodIds.add(foodId);
            }
        });

        if (selectedFoodIds.isEmpty()) {
            status.setText("Select at least one ingredient.");
            status.setToolTipText(null);
            return;
        }

        // Hide stale results while the validated request is running.
        rebuildRecipeTabs(List.of());
        generate.setEnabled(false);
        status.setText("Finding a recipe...");
        status.setToolTipText(null);

        // Run recipe generation off the Swing event dispatch thread to keep the UI responsive.
        activeSearch = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                controller.searchRecipes(selectedFoodIds, target, () -> request == searchRequest);
                return null;
            }

            @Override
            protected void done() {
                if (activeSearch != this) {
                    return;
                }
                activeSearch = null;
                try {
                    get();
                } catch (CancellationException exception) {
                    searchRequest++;
                    showStatus("Recipe search cancelled.");
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    searchRequest++;
                    showStatus("Recipe search interrupted.");
                } catch (ExecutionException exception) {
                    searchRequest++;
                    showStatus(exception.getCause() instanceof InterruptedException
                            ? "Recipe search interrupted." : "Could not generate a meal.");
                } finally {
                    generate.setEnabled(true);
                }
            }
        };
        activeSearch.execute();
    }

    private void rebuildRecipeTabs(List<GenerateMealViewModel.Recipe> recipes) {
        rebuildingTabs = true;
        try {
            recipeTabs.removeAll();
            for (GenerateMealViewModel.Recipe recipe : recipes) {
                recipeTabs.addTab(recipe.tabTitle, new JPanel());
            }
            recipeTabs.setSelectedIndex(-1);
            recipeTabs.setVisible(!recipes.isEmpty());
        } finally {
            rebuildingTabs = false;
        }
        renderRecipe(null);
    }

    private void renderRecipe(GenerateMealViewModel.Recipe recipe) {
        portions.setRowCount(0);
        recipeTitle.setText(recipe == null ? "" : recipe.title);
        recipeTitle.setVisible(recipe != null);
        String missing = recipe == null ? "" : recipe.missingIngredients;
        missingIngredients.setText(missing);
        missingIngredients.setToolTipText(missing.isBlank() ? null : missing);
        missingIngredients.setVisible(!missing.isBlank());

        if (recipe == null) {
            cookingInstructions.setText("");
        } else {
            showStatus(recipe.summary);
            resultBorder.setTitle(recipe.tableTitle);
            for (GenerateMealViewModel.Row row : recipe.rows) {
                portions.addRow(new Object[]{row.ingredient, row.amount, row.calories, row.protein, row.carbs, row.fat});
            }
            cookingInstructions.setText(recipe.instructions.isBlank()
                    ? "Cooking steps are unavailable for this recipe." : recipe.instructions);
            cookingInstructions.setCaretPosition(0);
        }

        resultList.setVisible(portions.getRowCount() > 0);
        instructionsPane.setVisible(recipe != null);
        revalidate();
        repaint();
    }

    private void showStatus(String message) {
        status.setText(message);
        status.setToolTipText(message.isBlank() ? null : message);
    }
}
