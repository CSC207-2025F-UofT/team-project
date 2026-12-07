package view;

import interface_adapter.generate_meal.GenerateMealController;
import interface_adapter.generate_meal.GenerateMealViewModel;
import interface_adapter.generate_meal.GenerateMealViewModel.MealSlotChoices;
import interface_adapter.generate_meal.GenerateMealViewModel.MealSlotOption;
import interface_adapter.generate_meal.GenerateMealViewModel.SaveResult;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;

/** Collects recipe preferences and displays generated ingredient portions in Swing. */
public final class GenerateMealView extends JPanel {
    private final GenerateMealController controller;
    private final GenerateMealViewModel viewModel;

    private final IngredientPicker ingredientPicker = new IngredientPicker();
    private final JTextField calorieTarget = new JTextField(8);
    private final JButton generate = new JButton("Generate meal");
    // The worker and request number are read and updated on the EDT.
    private SwingWorker<Void, Void> activeSearch;
    private long searchRequest;

    private final JLabel recipeTitle = new JLabel();
    private final JLabel originalSummary = new JLabel();
    private final JButton editIngredient = new JButton("Edit selected ingredient");
    private final JLabel status = new JLabel(" ");
    private final JLabel missingIngredients = new JLabel();
    private final JButton addDish = new JButton("Add Dish to Meal Plan");
    private final JLabel dishMessage = new JLabel();
    private SaveDishDialog saveDishDialog;
    private final JTabbedPane recipeTabs = new JTabbedPane();
    private final JTextArea cookingInstructions = new JTextArea(5, 40);
    private final JScrollPane instructionsPane = new JScrollPane(cookingInstructions);
    private final RecipeIngredientEditor ingredientEditor = new RecipeIngredientEditor(this::restoreSaveButton);
    private boolean rebuildingTabs;

    private final TitledBorder resultBorder =
            BorderFactory.createTitledBorder("Generated portions");
    private final DefaultTableModel portions = new DefaultTableModel(
            new String[]{"Ingredient", "Amount", "Calories (kcal)", "Protein (g)", "Carbs (g)", "Fat (g)",
                    "Recipe measure", "Original weight", "Weight source", "Nutrition"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JScrollPane resultList;
    private final JTable results = new JTable(portions);

    public GenerateMealView(GenerateMealController controller, GenerateMealViewModel viewModel) {
        super(new BorderLayout(0, 12));
        this.controller = controller;
        this.viewModel = viewModel;
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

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
        inputs.add(ingredientPicker, BorderLayout.CENTER);
        inputs.add(controls, BorderLayout.SOUTH);

        results.setFillsViewportHeight(true);
        results.setPreferredScrollableViewportSize(new Dimension(460, 140));
        results.getColumnModel().getColumn(0).setPreferredWidth(150);
        results.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        results.getSelectionModel().addListSelectionListener(event ->
                editIngredient.setEnabled(results.getSelectedRow() >= 0));
        editIngredient.setEnabled(false);
        editIngredient.setVisible(false);
        editIngredient.addActionListener(event -> openIngredientEditor());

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
        resultHeader.add(originalSummary);
        resultHeader.add(status);
        resultHeader.add(missingIngredients);
        addDish.setEnabled(false);
        addDish.addActionListener(event -> openSaveDishDialog());
        resultHeader.add(addDish);
        resultHeader.add(dishMessage);
        resultHeader.add(editIngredient);
        resultHeader.add(ingredientEditor);
        viewModel.addIngredientCorrectionListener(event -> {
            int recipeIndex = (Integer) event.getOldValue();
            if (recipeIndex != recipeTabs.getSelectedIndex()) {
                return;
            }
            String message = (String) event.getNewValue();
            if (!message.isEmpty()) {
                ingredientEditor.showError(message);
            } else {
                int selectedRow = results.getSelectedRow();
                renderRecipe(viewModel.getRecipes().get(recipeIndex));
                if (selectedRow >= 0) {
                    results.setRowSelectionInterval(selectedRow, selectedRow);
                }
            }
        });

        viewModel.addMealSlotChoicesListener(event -> {
            if (saveDishDialog != null) {
                saveDishDialog.showMealSlots((MealSlotChoices) event.getNewValue());
            }
        });
        viewModel.addSaveResultListener(event -> {
            if (saveDishDialog != null) {
                saveDishDialog.showSaveResult((SaveResult) event.getNewValue());
            }
        });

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
        viewModel.addIngredientChoicesListener(event -> ingredientPicker.setIngredients(viewModel.getIngredients()));
        ingredientPicker.setIngredients(viewModel.getIngredients());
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

    public void refreshIngredients() {
        controller.loadIngredients();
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

        List<String> selectedFoodIds = ingredientPicker.getSelectedFoodIds();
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
        ingredientEditor.setVisible(false);
        editIngredient.setVisible(recipe != null && !recipe.ingredientDetails.isEmpty());
        addDish.setEnabled(recipe != null && recipe.canSave());
        originalSummary.setText(recipe == null ? "" : recipe.originalSummary);
        originalSummary.setVisible(recipe != null && !recipe.originalSummary.isEmpty());
        dishMessage.setText(recipe == null ? "" : recipe.saveUnavailableReason);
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
            for (int index = 0; index < recipe.rows.size(); index++) {
                GenerateMealViewModel.Row row = recipe.rows.get(index);
                GenerateMealViewModel.IngredientDetails details = recipe.ingredientDetails.isEmpty()
                        ? null : recipe.ingredientDetails.get(index);
                portions.addRow(new Object[]{row.ingredient, row.amount, row.calories, row.protein, row.carbs, row.fat,
                        details == null ? "" : details.measure,
                        details == null ? "" : details.weight,
                        details == null ? "" : details.weightStatus,
                        details == null ? "" : details.nutritionStatus});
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

    private void openIngredientEditor() {
        int recipeIndex = recipeTabs.getSelectedIndex();
        int ingredientIndex = results.getSelectedRow();
        if (recipeIndex >= 0 && ingredientIndex >= 0) {
            GenerateMealViewModel.Recipe recipe = viewModel.getRecipes().get(recipeIndex);
            addDish.setEnabled(false);
            ingredientEditor.open(recipe.rows.get(ingredientIndex).ingredient,
                    recipe.ingredientDetails.get(ingredientIndex),
                    values -> controller.correctIngredient(recipeIndex, recipe, ingredientIndex, values));
        }
    }

    private void restoreSaveButton() {
        int selected = recipeTabs.getSelectedIndex();
        addDish.setEnabled(selected >= 0 && viewModel.getRecipes().get(selected).canSave());
    }

    private void openSaveDishDialog() {
        int selected = recipeTabs.getSelectedIndex();
        if (selected < 0) {
            return;
        }

        GenerateMealViewModel.Recipe recipe = viewModel.getRecipes().get(selected);
        if (!recipe.canSave()) {
            return;
        }

        SaveDishDialog dialog = new SaveDishDialog(recipe);
        saveDishDialog = dialog;
        try {
            dialog.loadSlotsForDate();
            dialog.setVisible(true);
        } finally {
            saveDishDialog = null;
            dialog.dispose();
        }
    }

    private final class SaveDishDialog extends JDialog {
        private final JTextField dateField = new JTextField(LocalDate.now().toString(), 10);
        private final JComboBox<String> slotSelector = new JComboBox<>();
        private final JButton saveButton = new JButton("Save Dish");
        private final JLabel message = new JLabel(" ");
        private List<MealSlotOption> slots = List.of();
        private LocalDate requestedDate;

        private SaveDishDialog(GenerateMealViewModel.Recipe recipe) {
            super(SwingUtilities.getWindowAncestor(GenerateMealView.this),
                    "Add Dish to Meal Plan", Dialog.ModalityType.APPLICATION_MODAL);
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);

            JLabel dateLabel = new JLabel("Date (YYYY-MM-DD)");
            dateLabel.setLabelFor(dateField);
            JLabel slotLabel = new JLabel("Meal slot");
            slotLabel.setLabelFor(slotSelector);
            JPanel fields = new JPanel(new GridLayout(2, 2, 8, 4));
            fields.add(dateLabel);
            fields.add(dateField);
            fields.add(slotLabel);
            fields.add(slotSelector);

            JTextArea preview = new JTextArea(
                    recipe.tabTitle + "\n\n"
                            + String.join("\n", recipe.dishPreview), 9, 36);
            preview.setEditable(false);

            JButton cancelButton = new JButton("Cancel");
            cancelButton.addActionListener(event -> dispose());
            saveButton.setEnabled(false);
            saveButton.addActionListener(event -> {
                int selectedSlot = slotSelector.getSelectedIndex();
                if (requestedDate == null || selectedSlot < 0 || selectedSlot >= slots.size()) {
                    return;
                }
                saveButton.setEnabled(false);
                controller.saveDish(requestedDate, slots.get(selectedSlot).id, recipe);
            });

            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.TRAILING));
            buttons.add(cancelButton);
            buttons.add(saveButton);
            JPanel footer = new JPanel(new BorderLayout());
            footer.add(message, BorderLayout.CENTER);
            footer.add(buttons, BorderLayout.SOUTH);

            JPanel content = new JPanel(new BorderLayout(0, 8));
            content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            content.add(fields, BorderLayout.NORTH);
            content.add(new JScrollPane(preview), BorderLayout.CENTER);
            content.add(footer, BorderLayout.SOUTH);
            setContentPane(content);

            dateField.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent event) {
                    loadSlotsForDate();
                }

                @Override
                public void removeUpdate(DocumentEvent event) {
                    loadSlotsForDate();
                }

                @Override
                public void changedUpdate(DocumentEvent event) {
                    loadSlotsForDate();
                }
            });

            pack();
            setLocationRelativeTo(GenerateMealView.this);
        }

        private void loadSlotsForDate() {
            requestedDate = null;
            slots = List.of();
            slotSelector.removeAllItems();
            slotSelector.setEnabled(false);
            saveButton.setEnabled(false);

            try {
                requestedDate = LocalDate.parse(dateField.getText().strip());
            } catch (DateTimeParseException exception) {
                controller.loadMealSlots(null);
                return;
            }

            message.setText("Loading meal slots...");
            controller.loadMealSlots(requestedDate);
        }

        private void showMealSlots(MealSlotChoices choices) {
            if (!Objects.equals(requestedDate, choices.date)) {
                return;
            }

            slots = choices.options;
            slotSelector.removeAllItems();
            for (MealSlotOption slot : slots) {
                slotSelector.addItem(slot.name);
            }
            slotSelector.setEnabled(!slots.isEmpty());
            saveButton.setEnabled(!slots.isEmpty());
            message.setText(choices.message.isEmpty() ? " " : choices.message);
        }

        private void showSaveResult(SaveResult result) {
            if (result.success) {
                dishMessage.setText(result.message);
                dispose();
            } else {
                message.setText(result.message);
                saveButton.setEnabled(slotSelector.getSelectedIndex() >= 0);
            }
        }
    }

    private void showStatus(String message) {
        status.setText(message);
        status.setToolTipText(message.isBlank() ? null : message);
    }
}
