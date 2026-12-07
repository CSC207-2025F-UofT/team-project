package view.daily_summary.planned_meal;

import interface_adapter.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionController;
import interface_adapter.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionViewModel;
import interface_adapter.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionViewModel.OptionItem;
import interface_adapter.planned_meal.planned_portion.change_planned_portion.ChangePlannedPortionController;
import interface_adapter.planned_meal.swap_planned_meals.SwapPlannedMealsController;
import interface_adapter.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionViewModel.PortionItem;
import interface_adapter.planned_meal.planned_portion.remove_planned_portion.RemovePlannedPortionController;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class AddPlannedPortionlView extends JPanel {

    private final JTextField dateField =
            new JTextField(LocalDate.now().toString());
    private final JComboBox<OptionItem> slotBox = new JComboBox<>();
    private final JComboBox<OptionItem> targetSlotBox = new JComboBox<>();
    private final JComboBox<OptionItem> foodBox = new JComboBox<>();
    private final JTextField gramsField = new JTextField();
    private final JLabel messageLabel = new JLabel(" ");

    private final AddPlannedPortionController addController;
    private final ChangePlannedPortionController changeController;
    private final AddPlannedPortionViewModel viewModel;
    private final RemovePlannedPortionController removeController;
    private final SwapPlannedMealsController swapController;
    private final JButton removeButton = new JButton("Remove Food");
    private final JButton swapButton = new JButton("Swap Meals");
    private final JComboBox<PortionItem> portionBox = new JComboBox<>();
    private final JTextField newGramsField = new JTextField();
    private final JButton loadPortionsButton = new JButton("Load Planned Foods");
    private final JButton changeButton = new JButton("Change Grams");

    private boolean portionsLoaded;

    private final JButton addButton =
            new JButton("Add to Planned Meal");

    private LocalDate loadedDate;

    public AddPlannedPortionlView(
            AddPlannedPortionController addController,
            ChangePlannedPortionController changeController,
            RemovePlannedPortionController removeController,
            SwapPlannedMealsController swapController,
            AddPlannedPortionViewModel viewModel) {
        this.addController = addController;
        this.changeController = changeController;
        this.removeController = removeController;
        this.swapController = swapController;
        this.viewModel = viewModel;


        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridLayout(7, 2, 10, 10));
        form.add(new JLabel("Date (YYYY-MM-DD):"));
        form.add(dateField);
        form.add(new JLabel("Meal slot:"));
        form.add(slotBox);
        form.add(new JLabel("Swap with:"));
        form.add(targetSlotBox);
        form.add(new JLabel("Food:"));
        form.add(foodBox);
        form.add(new JLabel("Add grams:"));
        form.add(gramsField);
        form.add(new JLabel("Planned food to edit:"));
        form.add(portionBox);
        form.add(new JLabel("New grams:"));
        form.add(newGramsField);

        JButton loadButton = new JButton("Load Options");
        loadButton.addActionListener(event -> loadOptions());
        loadPortionsButton.addActionListener(event -> loadPortions());
        changeButton.addActionListener(event -> changeGrams());
        addButton.addActionListener(event -> addMeal());
        removeButton.addActionListener(event -> removeFood());
        swapButton.addActionListener(event -> swapMeals());
        swapButton.setToolTipText(
                "Exchange the foods in the two selected meals.");

        JPanel buttons = new JPanel(new GridLayout(2, 3, 10, 8));
        buttons.add(loadButton);
        buttons.add(addButton);
        buttons.add(loadPortionsButton);
        buttons.add(changeButton);
        buttons.add(removeButton);
        buttons.add(swapButton);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(form);
        top.add(buttons);

        add(top, BorderLayout.NORTH);
        add(messageLabel, BorderLayout.SOUTH);

        slotBox.setEnabled(false);
        targetSlotBox.setEnabled(false);
        foodBox.setEnabled(false);
        addButton.setEnabled(false);
        portionBox.setEnabled(false);
        loadPortionsButton.setEnabled(false);
        changeButton.setEnabled(false);
        removeButton.setEnabled(false);
        swapButton.setEnabled(false);

        slotBox.addActionListener(event -> {
            clearPortions();
            OptionItem source = (OptionItem) slotBox.getSelectedItem();
            OptionItem target = (OptionItem) targetSlotBox.getSelectedItem();
            if (source != null && target != null
                    && source.getId().equals(target.getId())
                    && targetSlotBox.getItemCount() > 1) {
                targetSlotBox.setSelectedIndex(
                        slotBox.getSelectedIndex() == 0 ? 1 : 0);
            }
        });

        portionBox.addActionListener(event -> {
            PortionItem portion = (PortionItem) portionBox.getSelectedItem();
            if (portion != null) {
                newGramsField.setText(Double.toString(portion.getGrams()));
            }
        });

        viewModel.addPropertyChangeListener(event -> {
            if ("addPlannedMealOptions".equals(event.getPropertyName())) {
                showOptions();
            }
            else if ("plannedPortions".equals(event.getPropertyName())) {
                showPortions();
            }
            else if ("addPlannedMeal".equals(event.getPropertyName())) {
                messageLabel.setText(viewModel.getMessage());
                if (viewModel.isSuccess()) {
                    loadPortions();
                }
            }
        });
    }

    private void clearPortions() {
        viewModel.clearPortions();
        portionBox.removeAllItems();
        portionBox.setEnabled(false);
        changeButton.setEnabled(false);
        removeButton.setEnabled(false);
        newGramsField.setText("");
        portionsLoaded = false;
    }

    private void loadOptions() {
        loadedDate = null;
        clearPortions();
        loadPortionsButton.setEnabled(false);
        viewModel.clearOptions();
        slotBox.removeAllItems();
        targetSlotBox.removeAllItems();
        foodBox.removeAllItems();
        slotBox.setEnabled(false);
        targetSlotBox.setEnabled(false);
        foodBox.setEnabled(false);
        addButton.setEnabled(false);
        removeButton.setEnabled(false);
        swapButton.setEnabled(false);

        try {
            LocalDate date =
                    LocalDate.parse(dateField.getText().trim());
            addController.loadOptions(date);

            // The presenter updates the ViewModel during this call.
            if (viewModel.getMessage().isEmpty()) {
                loadedDate = date;
            }
        }
        catch (DateTimeParseException exception) {
            messageLabel.setText(
                    "Please enter a date as YYYY-MM-DD.");
        }
    }

    private void showOptions() {
        for (OptionItem slot : viewModel.getMealSlots()) {
            slotBox.addItem(slot);
            targetSlotBox.addItem(slot);
        }
        if (targetSlotBox.getItemCount() > 1) {
            targetSlotBox.setSelectedIndex(1);
        }
        for (OptionItem food : viewModel.getFoods()) {
            foodBox.addItem(food);
        }

        boolean hasSlots = slotBox.getItemCount() > 0;
        boolean hasFoods = foodBox.getItemCount() > 0;

        slotBox.setEnabled(hasSlots);
        targetSlotBox.setEnabled(targetSlotBox.getItemCount() > 1);
        foodBox.setEnabled(hasFoods);
        addButton.setEnabled(hasSlots && hasFoods);
        loadPortionsButton.setEnabled(hasSlots);
        swapButton.setEnabled(targetSlotBox.getItemCount() > 1);

        messageLabel.setText(hasSlots && hasFoods
                ? "Select a meal slot, food, and quantity."
                : "This date needs a meal slot or a food.");
    }

    private void addMeal() {
        try {
            LocalDate date =
                    LocalDate.parse(dateField.getText().trim());

            if (!date.equals(loadedDate)) {
                messageLabel.setText(
                        "Load options for this date first.");
                return;
            }

            OptionItem slot =
                    (OptionItem) slotBox.getSelectedItem();
            OptionItem food =
                    (OptionItem) foodBox.getSelectedItem();

            if (slot == null || food == null) {
                messageLabel.setText(
                        "Please select a meal slot and food.");
                return;
            }

            double grams =
                    Double.parseDouble(gramsField.getText().trim());

            addController.execute(
                    date, slot.getId(), food.getId(), grams);
        }
        catch (DateTimeParseException exception) {
            messageLabel.setText(
                    "Please enter a date as YYYY-MM-DD.");
        }
        catch (NumberFormatException exception) {
            messageLabel.setText(
                    "Please enter a valid number of grams.");
        }

    }
    private void loadPortions() {
        PortionItem selected = (PortionItem) portionBox.getSelectedItem();
        int selectedIndex = selected == null ? -1 : selected.getIndex();

        clearPortions();

        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            OptionItem slot = (OptionItem) slotBox.getSelectedItem();

            if (!date.equals(loadedDate) || slot == null) {
                messageLabel.setText("Load options for this date first.");
                return;
            }

            addController.loadPortions(date, slot.getId());

            if (portionsLoaded && selectedIndex >= 0
                    && portionBox.getItemCount() > 0) {
                portionBox.setSelectedIndex(
                        Math.min(selectedIndex, portionBox.getItemCount() - 1));
            }

            if (portionsLoaded && viewModel.getPortions().isEmpty()) {
                messageLabel.setText("No foods planned in this meal slot yet.");
            }
        }
        catch (DateTimeParseException exception) {
            messageLabel.setText("Please enter a date as YYYY-MM-DD.");
        }
    }

    private void showPortions() {
        portionsLoaded = true;

        for (PortionItem portion : viewModel.getPortions()) {
            portionBox.addItem(portion);
        }

        boolean hasPortions = portionBox.getItemCount() > 0;
        portionBox.setEnabled(hasPortions);
        changeButton.setEnabled(hasPortions);
        removeButton.setEnabled(hasPortions);
    }

    private void changeGrams() {
        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            OptionItem slot = (OptionItem) slotBox.getSelectedItem();
            PortionItem portion =
                    (PortionItem) portionBox.getSelectedItem();

            if (!date.equals(loadedDate) || slot == null) {
                messageLabel.setText("Load options for this date first.");
                return;
            }
            if (portion == null) {
                messageLabel.setText("Load and select a planned food first.");
                return;
            }

            double newGrams =
                    Double.parseDouble(newGramsField.getText().trim());

            changeController.execute(
                    date, slot.getId(), portion.getIndex(), newGrams);
        }
        catch (DateTimeParseException exception) {
            messageLabel.setText("Please enter a date as YYYY-MM-DD.");
        }
        catch (NumberFormatException exception) {
            messageLabel.setText("Please enter a valid number of grams.");
        }

    }
    private void removeFood() {
            try {
                LocalDate date = LocalDate.parse(dateField.getText().trim());
                OptionItem slot = (OptionItem) slotBox.getSelectedItem();
                PortionItem portion =
                        (PortionItem) portionBox.getSelectedItem();

                if (!date.equals(loadedDate) || slot == null) {
                    messageLabel.setText("Load options for this date first.");
                    return;
                }
                if (portion == null) {
                    messageLabel.setText("Load and select a planned food first.");
                    return;
                }

                removeController.execute(
                        date, slot.getId(), portion.getIndex());
            }
            catch (DateTimeParseException exception) {
                messageLabel.setText("Please enter a date as YYYY-MM-DD.");
            }
        }

    private void swapMeals() {
        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            OptionItem source = (OptionItem) slotBox.getSelectedItem();
            OptionItem target = (OptionItem) targetSlotBox.getSelectedItem();
            if (!date.equals(loadedDate) || source == null || target == null) {
                messageLabel.setText("Load options for this date first.");
                return;
            }
            if (source.getId().equals(target.getId())) {
                messageLabel.setText("Select two different meal slots.");
                return;
            }
            swapController.swap(date, source.getId(), target.getId());
        } catch (DateTimeParseException exception) {
            messageLabel.setText("Please enter a date as YYYY-MM-DD.");
        }
    }
}
