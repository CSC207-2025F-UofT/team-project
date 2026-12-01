package view;

import interface_adapter.meal_generator.MealGeneratorController;
import interface_adapter.meal_generator.MealGeneratorViewModel;
import use_case.meal_generator.RecipeCuisine;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;

/** Collects recipe preferences and displays generated ingredient portions in Swing. */
public final class MealGeneratorView extends JPanel {
    private final MealGeneratorController controller;
    private final MealGeneratorViewModel viewModel;
    private final JPanel choices = new JPanel();
    private final Map<JCheckBox, String> ingredients = new LinkedHashMap<>();
    private final JLabel emptyCatalog = new JLabel("Use the Add Food tab to save ingredients to your Food Bank.");
    private final JTextField calorieTarget = new JTextField(8);
    private final JComboBox<CuisineOption> cuisineChoice =
            new JComboBox<>(CuisineOption.values());
    private final JLabel status = new JLabel(" ");
    private final TitledBorder resultBorder =
            BorderFactory.createTitledBorder("Generated portions");
    private final DefaultTableModel portions = new DefaultTableModel(
            new String[]{"Ingredient", "Amount", "Calories (kcal)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public MealGeneratorView(MealGeneratorController controller, MealGeneratorViewModel viewModel) {
        super(new BorderLayout(0, 12));
        this.controller = controller;
        this.viewModel = viewModel;
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        choices.setLayout(new BoxLayout(choices, BoxLayout.Y_AXIS));
        refreshIngredients();
        JScrollPane ingredientList = new JScrollPane(choices);
        ingredientList.setPreferredSize(new Dimension(460, 190));
        ingredientList.setBorder(BorderFactory.createTitledBorder("Preferred ingredients"));

        JLabel targetLabel = new JLabel("Target calories (kcal)");
        targetLabel.setLabelFor(calorieTarget);
        JButton generate = new JButton("Generate meal");
        generate.addActionListener(event -> generate(generate));
        calorieTarget.addActionListener(event -> generate.doClick(0));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
        controls.add(targetLabel);
        controls.add(calorieTarget);
        JLabel cuisineLabel = new JLabel("Cuisine");
        cuisineLabel.setLabelFor(cuisineChoice);
        controls.add(cuisineLabel);
        controls.add(cuisineChoice);
        controls.add(generate);

        JPanel inputs = new JPanel(new BorderLayout(0, 12));
        inputs.add(ingredientList, BorderLayout.CENTER);
        inputs.add(controls, BorderLayout.SOUTH);

        JTable results = new JTable(portions);
        results.setFillsViewportHeight(true);
        results.setPreferredScrollableViewportSize(new Dimension(460, 140));
        results.getColumnModel().getColumn(0).setPreferredWidth(220);

        JScrollPane resultList = new JScrollPane(results);
        resultList.setBorder(resultBorder);

        JPanel meal = new JPanel(new GridLayout(2, 1, 0, 12));
        meal.add(inputs);
        meal.add(resultList);

        add(meal, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        viewModel.addResultListener(event -> {
            renderRecipe();
            generate.setEnabled(true);
        });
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
        if (viewModel.getIngredients().isEmpty()) {
            choices.add(emptyCatalog);
        }
        for (MealGeneratorViewModel.Ingredient ingredient : viewModel.getIngredients()) {
            String foodId = ingredient.getFoodId();
            JCheckBox checkbox = new JCheckBox(ingredient.getLabel(), selectedIds.contains(foodId));
            ingredients.put(checkbox, foodId);
            choices.add(checkbox);
        }
        choices.revalidate();
        choices.repaint();
    }

    private void generate(JButton button) {
        portions.setRowCount(0);
        resultBorder.setTitle("Generated portions");
        status.setToolTipText(null);
        repaint();

        double target;
        try {
            target = Double.parseDouble(calorieTarget.getText().strip());
            if (!Double.isFinite(target) || target <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException exception) {
            status.setText("Enter a positive calorie target.");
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
            return;
        }

        button.setEnabled(false);
        status.setText("Finding a recipe...");
        status.setToolTipText(null);

        // Run recipe generation off the Swing event dispatch thread to keep the UI responsive.
        CuisineOption selectedOption = (CuisineOption) cuisineChoice.getSelectedItem();
        RecipeCuisine selectedCuisine = selectedOption == null ? null : selectedOption.cuisine;
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                controller.searchRecipes(selectedFoodIds, target, selectedCuisine);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    status.setText("Recipe search interrupted.");
                    button.setEnabled(true);
                } catch (ExecutionException exception) {
                    status.setText(exception.getCause() instanceof InterruptedException
                            ? "Recipe search interrupted." : "Could not generate a meal.");
                    button.setEnabled(true);
                }
            }
        }.execute();
    }

    private enum CuisineOption {
        ANY(RecipeCuisine.ANY, "All cuisines"),
        CHINESE(RecipeCuisine.CHINESE, "Chinese"),
        JAPANESE(RecipeCuisine.JAPANESE, "Japanese"),
        WESTERN(RecipeCuisine.WESTERN, "Western"),
        THAI(RecipeCuisine.THAI, "Thai");

        private final RecipeCuisine cuisine;
        private final String label;

        CuisineOption(RecipeCuisine cuisine, String label) {
            this.cuisine = cuisine;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private void renderRecipe() {
        portions.setRowCount(0);
        resultBorder.setTitle(viewModel.getTableTitle());
        status.setText(viewModel.getStatus());
        status.setToolTipText(viewModel.getStatus());
        for (MealGeneratorViewModel.Row row : viewModel.getRows()) {
            portions.addRow(new Object[]{row.ingredient, row.amount, row.calories});
        }
        repaint();
    }
}
