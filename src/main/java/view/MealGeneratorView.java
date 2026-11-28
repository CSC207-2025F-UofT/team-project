package view;

import entity.FoodItem;
import interface_adapter.import_food.SearchExternalFoodController;
import interface_adapter.import_food.SearchExternalFoodViewModel;
import interface_adapter.meal_generator.MealGeneratorController;
import interface_adapter.meal_generator.MealGeneratorViewModel;
import use_case.meal_generator.RecipeCuisine;
import java.awt.GridLayout;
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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;

public final class MealGeneratorView extends JPanel {
    private final SearchExternalFoodController foodController;
    private final SearchExternalFoodViewModel foodViewModel;
    private final MealGeneratorController controller;
    private final MealGeneratorViewModel viewModel;
    private final JPanel choices = new JPanel();
    private final Map<JCheckBox, FoodItem> ingredients = new LinkedHashMap<>();
    private final Set<String> ingredientIds = new HashSet<>();
    private final JLabel emptyCatalog = new JLabel("Add a food to start selecting ingredients.");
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

    public MealGeneratorView(MealGeneratorController controller, MealGeneratorViewModel viewModel,
                             SearchExternalFoodController foodController,
                             SearchExternalFoodViewModel foodViewModel) {
        super(new BorderLayout(0, 12));
        this.controller = controller;
        this.viewModel = viewModel;
        this.foodController = foodController;
        this.foodViewModel = foodViewModel;
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        choices.setLayout(new BoxLayout(choices, BoxLayout.Y_AXIS));
        choices.add(emptyCatalog);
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

        add(createFoodSearchControls(), BorderLayout.NORTH);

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

    }

    public void refreshIngredients() {
        foodController.loadCatalog();
        for (SearchExternalFoodViewModel.Ingredient ingredient : foodViewModel.getCatalog()) {
            addIngredient(ingredient, false);
        }
        choices.revalidate();
        choices.repaint();
    }

    private boolean addIngredient(SearchExternalFoodViewModel.Ingredient item, boolean selected) {
        FoodItem food = item.food;
        if (!ingredientIds.add(food.getId())) {
            return false;
        }
        JCheckBox choice = new JCheckBox(item.label);
        choice.setSelected(selected);
        ingredients.put(choice, food);
        choices.add(choice);
        emptyCatalog.setVisible(false);
        return true;
    }

    private JPanel createFoodSearchControls() {
        JTextField query = new JTextField(16);
        JButton search = new JButton("Search ingredients");
        JComboBox<SearchExternalFoodViewModel.Option> results = new JComboBox<>();
        JButton add = new JButton("Add ingredient");
        add.setEnabled(false);
        JLabel searchStatus = new JLabel(" ");

        Runnable enableControls = () -> {
            search.setEnabled(true);
            results.setEnabled(true);
            add.setEnabled(results.getSelectedIndex() >= 0);
        };
        Runnable disableControls = () -> {
            search.setEnabled(false);
            add.setEnabled(false);
            results.setEnabled(false);
        };

        search.addActionListener(event -> {
            String foodName = query.getText();
            disableControls.run();
            results.removeAllItems();
            searchStatus.setText("Searching for ingredients...");
            runFoodRequest(() -> foodController.search(foodName), () -> {
                foodViewModel.getOptions().forEach(results::addItem);
                searchStatus.setText(foodViewModel.getSearchStatus());
            }, searchStatus, enableControls);
        });
        query.addActionListener(event -> search.doClick(0));

        add.addActionListener(event -> {
            SearchExternalFoodViewModel.Option result = results.getItemAt(results.getSelectedIndex());
            disableControls.run();
            searchStatus.setText("Loading nutrition data...");
            runFoodRequest(() -> foodController.select(result), () -> {
                if (foodViewModel.getSelectionError() != null) {
                    searchStatus.setText(foodViewModel.getSelectionError());
                    return;
                }
                SearchExternalFoodViewModel.Ingredient item = foodViewModel.getSelectedFood();
                if (!addIngredient(item, true)) {
                    ingredients.forEach((choice, existing) -> {
                        if (existing.getId().equals(item.food.getId())) {
                            choice.setSelected(true);
                        }
                    });
                }
                choices.revalidate();
                choices.repaint();
                searchStatus.setText("Ingredient selected.");
            }, searchStatus, enableControls);
        });

        JLabel queryLabel = new JLabel("Food name");
        queryLabel.setLabelFor(query);
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
        searchRow.add(queryLabel);
        searchRow.add(query);
        searchRow.add(search);

        JLabel resultsLabel = new JLabel("Search results");
        resultsLabel.setLabelFor(results);
        JPanel resultsRow = new JPanel(new BorderLayout(8, 0));
        resultsRow.add(resultsLabel, BorderLayout.LINE_START);
        resultsRow.add(results, BorderLayout.CENTER);
        resultsRow.add(add, BorderLayout.LINE_END);
        JPanel controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        searchRow.setAlignmentX(LEFT_ALIGNMENT);
        resultsRow.setAlignmentX(LEFT_ALIGNMENT);
        controls.add(searchRow);
        controls.add(resultsRow);
        controls.add(searchStatus);
        return controls;
    }

    private void runFoodRequest(Runnable request, Runnable render, JLabel searchStatus, Runnable onFinished) {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                request.run();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    render.run();
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    searchStatus.setText("Ingredient request interrupted.");
                } catch (ExecutionException exception) {
                    searchStatus.setText("Could not complete the ingredient request.");
                } finally {
                    onFinished.run();
                }
            }
        }.execute();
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

        List<FoodItem> availableFoods = new ArrayList<>();
        ingredients.forEach((checkbox, food) -> {
            if (checkbox.isSelected()) {
                availableFoods.add(food);
            }
        });

        if (availableFoods.isEmpty()) {
            status.setText("Select at least one ingredient.");
            return;
        }

        button.setEnabled(false);
        status.setText("Finding a recipe...");
        status.setToolTipText(null);

        CuisineOption selectedOption = (CuisineOption) cuisineChoice.getSelectedItem();
        RecipeCuisine selectedCuisine = selectedOption == null ? null : selectedOption.cuisine;
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                controller.searchRecipes(availableFoods, target, selectedCuisine);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    renderRecipe();
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    status.setText("Recipe search interrupted.");
                } catch (ExecutionException exception) {
                    status.setText(exception.getCause() instanceof InterruptedException
                            ? "Recipe search interrupted." : "Could not generate a meal.");
                } finally {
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
        resultBorder.setTitle(viewModel.getTableTitle());
        status.setText(viewModel.getStatus());
        status.setToolTipText(viewModel.getStatus());
        for (MealGeneratorViewModel.Row row : viewModel.getRows()) {
            portions.addRow(new Object[]{row.ingredient, row.amount, row.calories});
        }
        repaint();
    }
}
