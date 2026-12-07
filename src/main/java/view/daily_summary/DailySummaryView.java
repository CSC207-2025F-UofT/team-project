package view.daily_summary;

import entity.FoodPortion;
import interface_adapter.actual_meal.actual_meal_slot.add_actual_meal_slot.AddActualMealSlotController;
import interface_adapter.actual_meal.actual_meal_slot.add_actual_meal_slot.AddActualMealSlotViewModel;
import interface_adapter.actual_meal.actual_portion.add_actual_portion.AddActualPortionController;
import interface_adapter.actual_meal.actual_portion.add_actual_portion.AddActualPortionViewModel;
import interface_adapter.actual_meal.actual_portion.remove_actual_portion.RemoveActualPortionController;
import interface_adapter.actual_meal.actual_portion.remove_actual_portion.RemoveActualPortionViewModel;
import interface_adapter.actual_meal.actual_portion.change_actual_portion.ChangeActualPortionController;
import interface_adapter.actual_meal.actual_portion.change_actual_portion.ChangeActualPortionViewModel;
import interface_adapter.actual_meal.actual_meal_slot.remove_actual_meal_slot.RemoveActualMealSlotController;
import interface_adapter.actual_meal.actual_meal_slot.remove_actual_meal_slot.RemoveActualMealSlotViewModel;
import interface_adapter.daily_summary.DailySummaryController;
import interface_adapter.daily_summary.DailySummaryViewModel;
import interface_adapter.planned_meal.planned_meal_slot.add_planned_meal_slot.AddPlannedMealSlotController;
import interface_adapter.planned_meal.planned_meal_slot.remove_planned_meal_slot.RemovePlannedMealSlotController;
import interface_adapter.planned_meal.planned_meal_slot.PlannedMealSlotViewModel;
import interface_adapter.planned_meal.create_plan.CreatePlanController;
import interface_adapter.planned_meal.create_plan.CreatePlanViewModel;
import interface_adapter.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionController;
import interface_adapter.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionViewModel;
import interface_adapter.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionViewModel.OptionItem;
import interface_adapter.planned_meal.planned_portion.remove_planned_portion.RemovePlannedPortionController;
import interface_adapter.planned_meal.planned_portion.change_planned_portion.ChangePlannedPortionController;
import interface_adapter.planned_meal.swap_planned_meals.SwapPlannedMealsController;
import use_case.daily_summary.MealSummaryData;
import view.shared_components.MealDisplayData;
import view.shared_components.MealDisplayPanel;
import view.shared_components.SearchableFoodPicker;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * Displays planned and actual nutrition for a selected date.
 */
public class DailySummaryView extends JPanel {

    private final DailySummaryController controller;
    private final DailySummaryViewModel viewModel;

    private final MealDisplayPanel plannedPanel =
            new MealDisplayPanel("Planned");

    private final MealDisplayPanel actualPanel =
            new MealDisplayPanel("Actual");

    private final JButton previousButton = new JButton("◀");
    private final JButton nextButton = new JButton("▶");
    private final JButton dateButton = new JButton("Today");

    private final JLabel messageLabel = new JLabel(" ");

    private LocalDate selectedDate = LocalDate.now();
    private CreatePlanController createPlanController;
    private CreatePlanViewModel createPlanViewModel;
    private AddPlannedMealSlotController addSlotController;
    private RemovePlannedMealSlotController removeSlotController;
    private PlannedMealSlotViewModel slotEditViewModel;
    private AddPlannedPortionController addPlannedMealController;
    private AddPlannedPortionViewModel addPlannedMealViewModel;
    private RemovePlannedPortionController removePlannedPortionController;
    private AddPlannedPortionViewModel removePlannedMealViewModel;
    private ChangePlannedPortionController changePlannedPortionController;
    private AddPlannedPortionViewModel changePlannedMealViewModel;
    private SwapPlannedMealsController swapPlannedMealsController;
    private AddPlannedPortionViewModel swapPlannedMealsViewModel;
    private final Map<String, Integer> selectedPlannedPortions = new HashMap<>();
    private AddActualMealSlotController addActualSlotController;
    private AddActualMealSlotViewModel addActualSlotViewModel;
    private RemoveActualMealSlotController removeActualSlotController;
    private RemoveActualMealSlotViewModel removeActualSlotViewModel;
    private AddActualPortionController addActualFoodController;
    private AddActualPortionViewModel addActualFoodViewModel;
    private RemoveActualPortionController removeActualFoodController;
    private RemoveActualPortionViewModel removeActualFoodViewModel;
    private ChangeActualPortionController changeActualFoodController;
    private ChangeActualPortionViewModel changeActualFoodViewModel;
    private boolean actualMutationInProgress;

    /**
     * Creates the daily summary view.
     *
     * @param controller the daily summary controller
     * @param viewModel the daily summary view model
     */
    public DailySummaryView(
            DailySummaryController controller,
            DailySummaryViewModel viewModel) {

        this.controller = Objects.requireNonNull(controller);
        this.viewModel = Objects.requireNonNull(viewModel);

        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(16, 16, 16, 16));

        add(createHeader(), BorderLayout.NORTH);

        JPanel comparisonPanel =
                new JPanel(new GridLayout(1, 2, 12, 0));

        comparisonPanel.add(plannedPanel);

        comparisonPanel.add(actualPanel);

        add(comparisonPanel, BorderLayout.CENTER);
        add(messageLabel, BorderLayout.SOUTH);

        viewModel.addPropertyChangeListener(event -> {
            if (DailySummaryViewModel.DAILY_SUMMARY_PROPERTY
                    .equals(event.getPropertyName())) {

                if (SwingUtilities.isEventDispatchThread()) {
                    refreshView();
                }
                else {
                    SwingUtilities.invokeLater(this::refreshView);
                }
            }
        });

        updateDateNavigation();
    }

    /** Connects the Planned panel's slot controls to existing use cases. */
    public void configurePlannedMealSlots(
            CreatePlanController createPlanController,
            CreatePlanViewModel createPlanViewModel,
            AddPlannedMealSlotController addSlotController,
            RemovePlannedMealSlotController removeSlotController,
            PlannedMealSlotViewModel slotEditViewModel) {
        this.createPlanController = Objects.requireNonNull(createPlanController);
        this.createPlanViewModel = Objects.requireNonNull(createPlanViewModel);
        this.addSlotController = Objects.requireNonNull(addSlotController);
        this.removeSlotController = Objects.requireNonNull(removeSlotController);
        this.slotEditViewModel = Objects.requireNonNull(slotEditViewModel);
        plannedPanel.setEditActions(new MealDisplayPanel.EditActions() {
            @Override
            public void addMealSlot() {
                addPlannedSlot();
            }

            @Override
            public void removeMealSlot() {
                removePlannedSlot();
            }
        });
        plannedPanel.setEditingEnabled(isPlannedDateEditable());
    }

    /** Connects the Actual panel's slot controls to the Actual Meal use cases. */
    public void configureActualMealSlots(
            AddActualMealSlotController addController,
            AddActualMealSlotViewModel addViewModel,
            RemoveActualMealSlotController removeController,
            RemoveActualMealSlotViewModel removeViewModel) {
        addActualSlotController = Objects.requireNonNull(addController);
        addActualSlotViewModel = Objects.requireNonNull(addViewModel);
        removeActualSlotController = Objects.requireNonNull(removeController);
        removeActualSlotViewModel = Objects.requireNonNull(removeViewModel);
        actualPanel.setEditActions(new MealDisplayPanel.EditActions() {
            @Override
            public void addMealSlot() {
                addActualSlot();
            }

            @Override
            public void removeMealSlot() {
                removeActualSlot();
            }
        });
        actualPanel.setEditingEnabled(selectedDate.equals(LocalDate.now()));
    }

    /** Connects per-meal Actual food addition to its own controller. */
    public void configureActualFoodAdding(
            AddActualPortionController addController,
            AddActualPortionViewModel addViewModel) {
        addActualFoodController = Objects.requireNonNull(addController);
        addActualFoodViewModel = Objects.requireNonNull(addViewModel);
        actualPanel.setAddFoodAction(this::addActualFood);
        actualPanel.setEditingEnabled(selectedDate.equals(LocalDate.now()));
    }

    /** Connects per-meal Actual food removal to its own controller. */
    public void configureActualFoodRemoval(
            RemoveActualPortionController removeController,
            RemoveActualPortionViewModel removeViewModel) {
        removeActualFoodController = Objects.requireNonNull(removeController);
        removeActualFoodViewModel = Objects.requireNonNull(removeViewModel);
        actualPanel.setRemoveFoodAction(this::removeActualFood);
        actualPanel.setEditingEnabled(selectedDate.equals(LocalDate.now()));
    }

    /** Connects the Actual grams editor to its controller. */
    public void configureActualFoodChanging(
            ChangeActualPortionController changeController,
            ChangeActualPortionViewModel changeViewModel) {
        changeActualFoodController = Objects.requireNonNull(changeController);
        changeActualFoodViewModel = Objects.requireNonNull(changeViewModel);
        actualPanel.setChangeFoodAction(this::changeActualFood);
        actualPanel.setEditingEnabled(selectedDate.equals(LocalDate.now()));
    }

    /** Connects per-meal food addition without sharing state with the older form. */
    public void configurePlannedFoodAdding(
            AddPlannedPortionController addController,
            AddPlannedPortionViewModel addViewModel) {
        addPlannedMealController = Objects.requireNonNull(addController);
        addPlannedMealViewModel = Objects.requireNonNull(addViewModel);
        plannedPanel.setAddFoodAction(this::addPlannedFood);
        plannedPanel.setEditingEnabled(isPlannedDateEditable());
    }

    /** Connects per-meal food removal to the existing use case. */
    public void configurePlannedFoodRemoval(
            RemovePlannedPortionController removeController,
            AddPlannedPortionViewModel editViewModel) {
        removePlannedPortionController = Objects.requireNonNull(removeController);
        removePlannedMealViewModel = Objects.requireNonNull(editViewModel);
        plannedPanel.setRemoveFoodAction(this::removePlannedFood);
        plannedPanel.setEditingEnabled(isPlannedDateEditable());
    }

    /** Connects direct Planned portion editing to the existing use case. */
    public void configurePlannedFoodChanging(
            ChangePlannedPortionController changeController,
            AddPlannedPortionViewModel editViewModel) {
        changePlannedPortionController = Objects.requireNonNull(changeController);
        changePlannedMealViewModel = Objects.requireNonNull(editViewModel);
        plannedPanel.setChangeFoodAction(this::changePlannedFood);
        plannedPanel.setEditingEnabled(isPlannedDateEditable());
    }

    /** Connects per-meal swapping to the existing Planned Meal use case. */
    public void configurePlannedMealSwapping(
            SwapPlannedMealsController swapController,
            AddPlannedPortionViewModel editViewModel) {
        swapPlannedMealsController = Objects.requireNonNull(swapController);
        swapPlannedMealsViewModel = Objects.requireNonNull(editViewModel);
        plannedPanel.setSwapMealAction(this::swapPlannedMeal);
        plannedPanel.setEditingEnabled(isPlannedDateEditable());
    }

    private void removePlannedFood(String slotId) {
        if (!isPlannedDateEditable()) {
            return;
        }
        MealSummaryData meal = viewModel.getPlannedMeals().stream()
                .filter(summary -> summary.getSlotId().equals(slotId))
                .findFirst().orElse(null);
        if (meal == null || meal.getPlannedPortions().isEmpty()) {
            messageLabel.setText("This meal has no planned food to remove.");
            return;
        }

        List<FoodPortion> portions = meal.getPlannedPortions();
        PortionChoice[] choices = new PortionChoice[portions.size()];
        for (int index = 0; index < portions.size(); index++) {
            FoodPortion portion = portions.get(index);
            String weight = portion.hasPartialWeight() ? "incomplete weight"
                    : String.format(Locale.US, "%.1f g", portion.getQuantityGrams());
            choices[index] = new PortionChoice(index, (index + 1) + ". " + portion.getFoodName() + " — " + weight);
        }
        PortionChoice selected = (PortionChoice) JOptionPane.showInputDialog(this,
                "Choose a planned food portion:", "Remove Food from " + meal.getSlotName(),
                JOptionPane.PLAIN_MESSAGE, null, choices, choices[0]);
        if (selected == null) {
            return;
        }
        int confirmation = JOptionPane.showConfirmDialog(this,
                "Remove " + selected + " from " + meal.getSlotName() + "?",
                "Confirm Removal", JOptionPane.OK_CANCEL_OPTION);
        if (confirmation != JOptionPane.OK_OPTION) {
            return;
        }

        removePlannedPortionController.execute(selectedDate, slotId, selected.index);
        if (removePlannedMealViewModel.isSuccess()) {
            refreshSummary();
        } else {
            messageLabel.setText(removePlannedMealViewModel.getMessage());
        }
    }

    private void changePlannedFood(String slotId) {
        if (!isPlannedDateEditable()) {
            return;
        }
        MealSummaryData meal = viewModel.getPlannedMeals().stream()
                .filter(summary -> summary.getSlotId().equals(slotId))
                .findFirst().orElse(null);
        if (meal == null || meal.getPlannedPortions().isEmpty()) {
            messageLabel.setText("This meal has no planned food to edit.");
            return;
        }

        List<FoodPortion> portions = meal.getPlannedPortions();
        List<PortionChoice> choices = new ArrayList<>();
        for (int index = 0; index < portions.size(); index++) {
            FoodPortion portion = portions.get(index);
            if (!portion.hasPartialWeight()) {
                choices.add(new PortionChoice(index, String.format(Locale.US, "%d. %s — %.1f g",
                        index + 1, portion.getFoodName(), portion.getQuantityGrams())));
            }
        }
        if (choices.isEmpty()) {
            messageLabel.setText("This meal has no portions with a complete weight to edit.");
            return;
        }
        int lastSelected = selectedPlannedPortions.getOrDefault(slotId, 0);
        PortionChoice initial = choices.stream().filter(choice -> choice.index == lastSelected)
                .findFirst().orElse(choices.get(0));
        JComboBox<PortionChoice> portionBox = new JComboBox<>(choices.toArray(PortionChoice[]::new));
        portionBox.setSelectedItem(initial);
        JTextField gramsField = new JTextField(Double.toString(portions.get(initial.index).getQuantityGrams()));
        portionBox.addActionListener(event -> {
            PortionChoice selected = (PortionChoice) portionBox.getSelectedItem();
            if (selected != null) {
                gramsField.setText(Double.toString(
                        portions.get(selected.index).getQuantityGrams()));
            }
        });

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Planned food portion:"));
        form.add(portionBox);
        form.add(new JLabel("New grams:"));
        form.add(gramsField);
        int result = JOptionPane.showConfirmDialog(this, form,
                "Change Grams in " + meal.getSlotName(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        PortionChoice selected = (PortionChoice) portionBox.getSelectedItem();
        if (selected == null) {
            messageLabel.setText("Please select a planned food portion.");
            return;
        }
        double newGrams;
        try {
            newGrams = Double.parseDouble(gramsField.getText().strip());
        } catch (NumberFormatException exception) {
            messageLabel.setText("Enter a positive quantity in grams.");
            return;
        }
        if (!Double.isFinite(newGrams) || newGrams <= 0) {
            messageLabel.setText("Enter a positive quantity in grams.");
            return;
        }

        changePlannedPortionController.execute(selectedDate, slotId,
                selected.index, newGrams);
        if (changePlannedMealViewModel.isSuccess()) {
            selectedPlannedPortions.put(slotId, selected.index);
            refreshSummary();
        }
        messageLabel.setText(changePlannedMealViewModel.getMessage());
    }

    private void swapPlannedMeal(String sourceSlotId) {
        if (!isPlannedDateEditable()) {
            return;
        }
        SlotChoice[] targets = viewModel.getPlannedMeals().stream()
                .filter(meal -> !meal.getSlotId().equals(sourceSlotId))
                .map(meal -> new SlotChoice(meal.getSlotId(), meal.getSlotName()))
                .toArray(SlotChoice[]::new);
        if (targets.length == 0) {
            messageLabel.setText("Choose another planned meal to swap with.");
            return;
        }
        SlotChoice target = (SlotChoice) JOptionPane.showInputDialog(this,
                "Swap this meal's planned foods with:", "Swap Planned Meals",
                JOptionPane.PLAIN_MESSAGE, null, targets, targets[0]);
        if (target == null) {
            return;
        }
        swapPlannedMealsController.swap(selectedDate, sourceSlotId, target.id);
        if (swapPlannedMealsViewModel.isSuccess()) {
            refreshSummary();
        }
        messageLabel.setText(swapPlannedMealsViewModel.getMessage());
    }

    private static final class PortionChoice {
        private final int index;
        private final String label;

        private PortionChoice(int index, String label) {
            this.index = index;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private void addPlannedFood(String slotId) {
        if (!isPlannedDateEditable()) {
            return;
        }
        addPlannedMealController.loadOptions(selectedDate);
        if (!addPlannedMealViewModel.getMessage().isEmpty()) {
            messageLabel.setText(addPlannedMealViewModel.getMessage());
            return;
        }
        List<OptionItem> foods = addPlannedMealViewModel.getFoods();
        if (foods.isEmpty()) {
            messageLabel.setText("Add a food to your Food Bank first.");
            return;
        }

        SearchableFoodPicker<OptionItem> foodPicker = new SearchableFoodPicker<>(foods);
        JTextField gramsField = new JTextField();
        JPanel form = foodForm(foodPicker, gramsField);

        String mealName = viewModel.getPlannedMeals().stream()
                .filter(meal -> meal.getSlotId().equals(slotId))
                .map(MealSummaryData::getSlotName)
                .findFirst().orElse("Planned Meal");
        int result = JOptionPane.showConfirmDialog(this, form, "Add Food to " + mealName,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        double grams;
        try {
            grams = Double.parseDouble(gramsField.getText().strip());
        } catch (NumberFormatException exception) {
            messageLabel.setText("Enter a positive quantity in grams.");
            return;
        }
        if (!Double.isFinite(grams) || grams <= 0) {
            messageLabel.setText("Enter a positive quantity in grams.");
            return;
        }
        OptionItem selectedFood = foodPicker.getSelectedFood();
        if (selectedFood == null) {
            messageLabel.setText("Please select a food.");
            return;
        }
        addPlannedMealController.execute(selectedDate, slotId, selectedFood.getId(), grams);
        if (addPlannedMealViewModel.isSuccess()) {
            refreshSummary();
        } else {
            messageLabel.setText(addPlannedMealViewModel.getMessage());
        }
    }

    private void addActualFood(String slotId) {
        if (actualMutationInProgress || !selectedDate.equals(LocalDate.now())) {
            return;
        }
        addActualFoodController.loadFoods();
        if (!addActualFoodViewModel.getMessage().isEmpty()) {
            messageLabel.setText(addActualFoodViewModel.getMessage());
            return;
        }
        List<AddActualPortionViewModel.FoodOption> foods =
                addActualFoodViewModel.getFoods();
        if (foods.isEmpty()) {
            messageLabel.setText("Add a food to your Food Bank first.");
            return;
        }

        String slotName = viewModel.getActualMeals().stream()
                .filter(meal -> meal.getSlotId().equals(slotId))
                .map(MealSummaryData::getSlotName)
                .findFirst().orElse("Actual Meal");
        SearchableFoodPicker<AddActualPortionViewModel.FoodOption> foodPicker =
                new SearchableFoodPicker<>(foods);
        JTextField gramsField = new JTextField();
        JPanel form = foodForm(foodPicker, gramsField);

        int result = JOptionPane.showConfirmDialog(this, form,
                "Add Food to " + slotName, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        double grams;
        try {
            grams = Double.parseDouble(gramsField.getText().strip());
        } catch (NumberFormatException exception) {
            messageLabel.setText("Enter a positive quantity in grams.");
            return;
        }
        AddActualPortionViewModel.FoodOption selectedFood = foodPicker.getSelectedFood();
        if (selectedFood == null) {
            messageLabel.setText("Please select a food.");
            return;
        }
        LocalDate date = selectedDate;
        String foodId = selectedFood.getId();
        startActualMutation(
                () -> addActualFoodController.execute(date, slotId, foodId, grams),
                addActualFoodViewModel::isSuccess,
                addActualFoodViewModel::getMessage);
    }

    private void removeActualFood(String slotId) {
        if (actualMutationInProgress || !selectedDate.equals(LocalDate.now())) {
            return;
        }
        removeActualFoodController.loadOptions(selectedDate, slotId);
        if (!removeActualFoodViewModel.getMessage().isEmpty()) {
            messageLabel.setText(removeActualFoodViewModel.getMessage());
            return;
        }
        List<RemoveActualPortionViewModel.PortionOption> options =
                removeActualFoodViewModel.getOptions();
        if (options.isEmpty()) {
            messageLabel.setText("This meal has no actual food to remove.");
            return;
        }

        String slotName = viewModel.getActualMeals().stream()
                .filter(meal -> meal.getSlotId().equals(slotId))
                .map(MealSummaryData::getSlotName)
                .findFirst().orElse("Actual Meal");
        RemoveActualPortionViewModel.PortionOption selected =
                (RemoveActualPortionViewModel.PortionOption) JOptionPane.showInputDialog(
                        this, "Choose an actual food portion:",
                        "Remove Food from " + slotName,
                        JOptionPane.PLAIN_MESSAGE, null, options.toArray(), options.get(0));
        if (selected == null) {
            return;
        }
        int confirmation = JOptionPane.showConfirmDialog(this,
                "Remove " + selected + " from " + slotName + "?",
                "Confirm Removal", JOptionPane.OK_CANCEL_OPTION);
        if (confirmation != JOptionPane.OK_OPTION) {
            return;
        }

        LocalDate date = selectedDate;
        String mealId = selected.getRecordedMealId();
        int portionIndex = selected.getPortionIndex();
        startActualMutation(
                () -> removeActualFoodController.execute(date, slotId, mealId, portionIndex),
                removeActualFoodViewModel::isSuccess,
                removeActualFoodViewModel::getMessage);
    }

    private void changeActualFood(String slotId) {
        if (actualMutationInProgress || !selectedDate.equals(LocalDate.now())) {
            return;
        }
        changeActualFoodController.loadOptions(selectedDate, slotId);
        if (!changeActualFoodViewModel.getMessage().isEmpty()) {
            messageLabel.setText(changeActualFoodViewModel.getMessage());
            return;
        }
        List<ChangeActualPortionViewModel.PortionOption> options =
                changeActualFoodViewModel.getOptions();
        if (options.isEmpty()) {
            messageLabel.setText("This meal has no actual food to edit.");
            return;
        }

        String slotName = viewModel.getActualMeals().stream()
                .filter(meal -> meal.getSlotId().equals(slotId))
                .map(MealSummaryData::getSlotName)
                .findFirst().orElse("Actual Meal");
        JComboBox<ChangeActualPortionViewModel.PortionOption> portionBox =
                new JComboBox<>(options.toArray(
                        new ChangeActualPortionViewModel.PortionOption[0]));
        JTextField gramsField = new JTextField(
                Double.toString(options.get(0).getGrams()));
        portionBox.addActionListener(event -> {
            ChangeActualPortionViewModel.PortionOption selection =
                    (ChangeActualPortionViewModel.PortionOption) portionBox.getSelectedItem();
            if (selection != null) {
                gramsField.setText(Double.toString(selection.getGrams()));
            }
        });
        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Food portion:"));
        form.add(portionBox);
        form.add(new JLabel("New grams:"));
        form.add(gramsField);

        int result = JOptionPane.showConfirmDialog(this, form,
                "Change Grams in " + slotName, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        double newGrams;
        try {
            newGrams = Double.parseDouble(gramsField.getText().strip());
        } catch (NumberFormatException exception) {
            messageLabel.setText("Enter a positive quantity in grams.");
            return;
        }
        ChangeActualPortionViewModel.PortionOption selected =
                (ChangeActualPortionViewModel.PortionOption) portionBox.getSelectedItem();
        if (selected == null) {
            messageLabel.setText("Please select an actual food portion.");
            return;
        }
        LocalDate date = selectedDate;
        String mealId = selected.getRecordedMealId();
        int portionIndex = selected.getPortionIndex();
        startActualMutation(
                () -> changeActualFoodController.execute(
                        date, slotId, mealId, portionIndex, newGrams),
                changeActualFoodViewModel::isSuccess,
                changeActualFoodViewModel::getMessage);
    }

    /** Runs one Actual edit at a time while keeping JSON writes off the EDT. */
    boolean startActualMutation(Runnable command, BooleanSupplier succeeded,
                                Supplier<String> resultMessage) {
        if (actualMutationInProgress || !selectedDate.equals(LocalDate.now())) {
            return false;
        }
        actualMutationInProgress = true;
        updateActualEditingControls();
        messageLabel.setText("Saving actual meal...");

        new SwingWorker<ActualMutationResult, Void>() {
            @Override
            protected ActualMutationResult doInBackground() {
                command.run();
                return new ActualMutationResult(succeeded.getAsBoolean(), resultMessage.get());
            }

            @Override
            protected void done() {
                actualMutationInProgress = false;
                try {
                    ActualMutationResult result = get();
                    if (result.success) {
                        refreshSummary();
                    }
                    messageLabel.setText(result.message);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    messageLabel.setText("Could not confirm the save. Check the meal before retrying.");
                } catch (ExecutionException | CancellationException exception) {
                    refreshSummary();
                    messageLabel.setText("Could not confirm the save. Check the meal before retrying.");
                } finally {
                    updateActualEditingControls();
                }
            }
        }.execute();
        return true;
    }

    private void updateActualEditingControls() {
        actualPanel.setEditingEnabled(selectedDate.equals(LocalDate.now())
                && !actualMutationInProgress);
        actualPanel.updateData(createDisplayData(false), viewModel.getActualTotal());
        updateDateNavigation();
    }

    private static final class ActualMutationResult {
        private final boolean success;
        private final String message;

        private ActualMutationResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }

    private void addPlannedSlot() {
        if (!isPlannedDateEditable()) {
            return;
        }
        if (!viewModel.isPlanExists()) {
            String rawNames = JOptionPane.showInputDialog(this,
                    "Meal slots (separate with commas):", "Breakfast, Lunch, Dinner");
            if (rawNames == null) {
                return;
            }
            List<String> names = rawNames.isBlank() ? List.of()
                    : Arrays.asList(rawNames.split(",", -1));
            createPlanController.execute(selectedDate, names);
            if (!createPlanViewModel.getErrorMessage().isEmpty()) {
                messageLabel.setText(createPlanViewModel.getErrorMessage());
                return;
            }
            refreshSummary();
            messageLabel.setText("Plan created for " + selectedDate + ".");
        } else {
            String name = JOptionPane.showInputDialog(this, "Meal slot name:",
                    "Add Meal Slot", JOptionPane.PLAIN_MESSAGE);
            if (name == null) {
                return;
            }
            if (name.isBlank()) {
                messageLabel.setText("Meal slot name cannot be empty.");
                return;
            }
            String afterSlotId = null;
            if (!viewModel.getPlannedMeals().isEmpty()) {
                SlotChoice choice = chooseSlot("Add after which meal slot?");
                if (choice == null) {
                    return;
                }
                afterSlotId = choice.id;
            }
            addSlotController.execute(selectedDate, afterSlotId, name.strip());
            if (!slotEditViewModel.isSuccess()) {
                messageLabel.setText(slotEditViewModel.getMessage());
                return;
            }
            refreshSummary();
        }
    }

    private void removePlannedSlot() {
        if (!isPlannedDateEditable()) {
            return;
        }
        SlotChoice choice = chooseSlot("Remove which meal slot?");
        if (choice == null) {
            return;
        }
        int confirmation = JOptionPane.showConfirmDialog(this,
                "Remove " + choice.name + " and its planned foods?",
                "Remove Meal Slot", JOptionPane.OK_CANCEL_OPTION);
        if (confirmation != JOptionPane.OK_OPTION) {
            return;
        }
        removeSlotController.execute(selectedDate, choice.id);
        if (slotEditViewModel.isSuccess()) {
            refreshSummary();
        } else {
            messageLabel.setText(slotEditViewModel.getMessage());
        }
    }

    private void addActualSlot() {
        if (actualMutationInProgress || !selectedDate.equals(LocalDate.now())) {
            return;
        }
        String name = JOptionPane.showInputDialog(this,
                "Actual meal slot name:", "Add Actual Meal Slot",
                JOptionPane.PLAIN_MESSAGE);
        if (name == null) {
            return;
        }
        addActualSlotController.execute(selectedDate, name);
        if (addActualSlotViewModel.isSuccess()) {
            refreshSummary();
        }
        messageLabel.setText(addActualSlotViewModel.getMessage());
    }

    private void removeActualSlot() {
        if (actualMutationInProgress || !selectedDate.equals(LocalDate.now())) {
            return;
        }
        removeActualSlotController.loadOptions(selectedDate);
        if (!removeActualSlotViewModel.getMessage().isEmpty()) {
            messageLabel.setText(removeActualSlotViewModel.getMessage());
            return;
        }
        List<RemoveActualMealSlotViewModel.SlotOption> options =
                removeActualSlotViewModel.getOptions();
        if (options.isEmpty()) {
            messageLabel.setText("There are no actual meal slots to remove.");
            return;
        }

        RemoveActualMealSlotViewModel.SlotOption selected =
                (RemoveActualMealSlotViewModel.SlotOption) JOptionPane.showInputDialog(
                        this, "Choose an actual meal slot:", "Remove Actual Meal Slot",
                        JOptionPane.PLAIN_MESSAGE, null,
                        options.toArray(), options.get(0));
        if (selected == null) {
            return;
        }
        int confirmation = JOptionPane.showConfirmDialog(this,
                "Remove " + selected + " and all its recorded foods?",
                "Confirm Actual Meal Slot Removal", JOptionPane.OK_CANCEL_OPTION);
        if (confirmation != JOptionPane.OK_OPTION) {
            return;
        }

        removeActualSlotController.execute(selectedDate, selected.getId());
        if (removeActualSlotViewModel.isSuccess()) {
            refreshSummary();
        }
        messageLabel.setText(removeActualSlotViewModel.getMessage());
    }

    private SlotChoice chooseSlot(String prompt) {
        SlotChoice[] choices = viewModel.getPlannedMeals().stream()
                .map(meal -> new SlotChoice(meal.getSlotId(), meal.getSlotName()))
                .toArray(SlotChoice[]::new);
        if (choices.length == 0) {
            return null;
        }
        return (SlotChoice) JOptionPane.showInputDialog(this, prompt, "Meal Slots",
                JOptionPane.PLAIN_MESSAGE, null, choices, choices[0]);
    }

    private static final class SlotChoice {
        private final String id;
        private final String name;

        private SlotChoice(String id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    /**
     * Creates the page heading and date navigation.
     */
    private JPanel createHeader() {

        JPanel header = new JPanel();

        header.setLayout(
                new BoxLayout(header, BoxLayout.Y_AXIS)
        );

        JLabel title = new JLabel("Daily Summary");

        title.setFont(
                title.getFont().deriveFont(Font.BOLD, 28f)
        );

        JLabel description = new JLabel(
                "Compare your planned and actual nutrition "
                        + "for a specific day."
        );

        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(description);
        header.add(Box.createVerticalStrut(12));

        JPanel navigation = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

        navigation.setAlignmentX(Component.LEFT_ALIGNMENT);

        previousButton.addActionListener(event ->
                loadDate(selectedDate.minusDays(1))
        );

        nextButton.addActionListener(event ->
                loadDate(selectedDate.plusDays(1))
        );

        dateButton.addActionListener(event ->
                selectDate()
        );

        navigation.add(previousButton);
        navigation.add(dateButton);
        navigation.add(nextButton);

        header.add(navigation);

        return header;
    }

    /**
     * Opens a date selection dialog.
     */
    private void selectDate() {

        ZoneId zone = ZoneId.systemDefault();

        Date current = Date.from(
                selectedDate.atStartOfDay(zone).toInstant()
        );

        SpinnerDateModel model = new SpinnerDateModel();

        model.setValue(current);

        JSpinner spinner = new JSpinner(model);

        spinner.setEditor(
                new JSpinner.DateEditor(spinner, "yyyy-MM-dd")
        );

        int result = JOptionPane.showConfirmDialog(
                this,
                spinner,
                "Select Date",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {

            try {
                spinner.commitEdit();
            } catch (java.text.ParseException exception) {
                messageLabel.setText("Please enter a valid date.");
                return;
            }

            Date chosenDate = (Date) spinner.getValue();

            LocalDate date = chosenDate.toInstant()
                    .atZone(zone)
                    .toLocalDate();

            loadDate(date);
        }
    }

    /**
     * Requests the daily summary for the given date.
     *
     * @param date the requested date
     */
    private void loadDate(LocalDate date) {
        if (actualMutationInProgress) {
            return;
        }
        controller.execute(date);
    }

    /**
     * Refreshes the view after a ViewModel update.
     */
    private void refreshView() {

        String error = viewModel.getErrorMessage();

        if (error != null && !error.isEmpty()) {
            messageLabel.setText(error);
            return;
        }

        selectedDate = viewModel.getDate();
        plannedPanel.setEditingEnabled(isPlannedDateEditable());
        plannedPanel.setAddSlotButtonTooltip(viewModel.isPlanExists()
                ? "Add meal slot" : "Create plan");
        actualPanel.setEditingEnabled(selectedDate.equals(LocalDate.now())
                && !actualMutationInProgress);

        plannedPanel.updateData(
                createDisplayData(true),
                viewModel.getPlannedTotal()
        );

        actualPanel.updateData(
                createDisplayData(false),
                viewModel.getActualTotal()
        );

        messageLabel.setText(" ");

        updateDateNavigation();

        revalidate();
        repaint();
    }

    /**
     * Converts meal summaries into reusable meal display data.
     *
     * @param planned whether to display planned or actual meals
     * @return the display data for the selected side
     */
    private List<MealDisplayData> createDisplayData(boolean planned) {

        List<MealDisplayData> displayData = new ArrayList<>();

        List<MealSummaryData> meals = planned
                ? viewModel.getPlannedMeals() : viewModel.getActualMeals();
        for (MealSummaryData meal : meals) {

            displayData.add(new MealDisplayData(
                    meal.getSlotId(),
                    meal.getSlotName(),
                    planned
                            ? meal.getPlannedPortions()
                            : meal.getActualPortions(),
                    planned
                            ? meal.getPlannedTotal()
                            : meal.getActualTotal()
            ));
        }

        return displayData;
    }

    /**
     * Updates the date label and navigation buttons.
     */
    private void updateDateNavigation() {

        boolean isToday =
                selectedDate.equals(LocalDate.now());

        dateButton.setText(
                isToday ? "Today ▼"
                        : selectedDate.toString() + " ▼"
        );

        previousButton.setEnabled(!actualMutationInProgress);
        dateButton.setEnabled(!actualMutationInProgress);
        nextButton.setEnabled(!actualMutationInProgress);
    }

    private boolean isPlannedDateEditable() {
        return !selectedDate.isBefore(LocalDate.now());
    }

    /**
     * Reloads the summary for the currently selected date.
     */
    public void refreshSummary() {

        loadDate(selectedDate);
    }

    private static JPanel foodForm(JPanel foodPicker, JTextField gramsField) {
        JPanel form = new JPanel(new BorderLayout(8, 8));
        form.add(new JLabel("Food (type, then select a match):"), BorderLayout.NORTH);
        form.add(foodPicker, BorderLayout.CENTER);

        JPanel gramsRow = new JPanel(new BorderLayout(8, 0));
        gramsRow.add(new JLabel("Grams:"), BorderLayout.WEST);
        gramsRow.add(gramsField, BorderLayout.CENTER);
        form.add(gramsRow, BorderLayout.SOUTH);
        return form;
    }
}
