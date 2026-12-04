package view;

import interface_adapter.daily_summary.DailySummaryController;
import interface_adapter.daily_summary.DailySummaryViewModel;
import interface_adapter.edit_meal_slot.AddMealSlotController;
import interface_adapter.edit_meal_slot.RemoveMealSlotController;
import interface_adapter.edit_meal_slot.MealSlotEditViewModel;
import interface_adapter.meal_planning.CreatePlanController;
import interface_adapter.meal_planning.CreatePlanViewModel;
import use_case.daily_summary.MealSummaryData;
import view.components.MealDisplayData;
import view.components.MealDisplayPanel;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * Displays planned and actual nutrition for a selected date.
 */
public class DailySummaryView extends JPanel {

    private final DailySummaryController controller;
    private final DailySummaryViewModel viewModel;

    private final MealDisplayPanel plannedPanel =
            new MealDisplayPanel("Planned");

    private final MealDisplayPanel actualPanel =
            new MealDisplayPanel("Actual (Not Connected)");

    private final JButton previousButton = new JButton("◀");
    private final JButton nextButton = new JButton("▶");
    private final JButton dateButton = new JButton("Today");

    private final JLabel messageLabel = new JLabel(" ");

    private LocalDate selectedDate = LocalDate.now();
    private CreatePlanController createPlanController;
    private CreatePlanViewModel createPlanViewModel;
    private AddMealSlotController addSlotController;
    private RemoveMealSlotController removeSlotController;
    private MealSlotEditViewModel slotEditViewModel;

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

        JPanel unavailablePanel = new JPanel(new BorderLayout());
        unavailablePanel.add(
                new JLabel("Actual food recording is not connected.",
                        JLabel.CENTER),
                BorderLayout.CENTER
        );

        comparisonPanel.add(unavailablePanel);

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
            AddMealSlotController addSlotController,
            RemoveMealSlotController removeSlotController,
            MealSlotEditViewModel slotEditViewModel) {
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
        plannedPanel.setEditingEnabled(selectedDate.equals(LocalDate.now()));
    }

    private void addPlannedSlot() {
        if (!selectedDate.equals(LocalDate.now())) {
            return;
        }
        String name = JOptionPane.showInputDialog(this, "Meal slot name:", "Add Meal Slot",
                JOptionPane.PLAIN_MESSAGE);
        if (name == null) {
            return;
        }
        if (name.isBlank()) {
            messageLabel.setText("Meal slot name cannot be empty.");
            return;
        }

        if (!viewModel.isPlanExists()) {
            createPlanController.execute(selectedDate, List.of(name.strip()));
            if (!createPlanViewModel.getErrorMessage().isEmpty()) {
                messageLabel.setText(createPlanViewModel.getErrorMessage());
                return;
            }
        } else {
            String afterSlotId = null;
            if (!viewModel.getMealSummaries().isEmpty()) {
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
        }
        refreshSummary();
    }

    private void removePlannedSlot() {
        if (!selectedDate.equals(LocalDate.now())) {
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

    private SlotChoice chooseSlot(String prompt) {
        SlotChoice[] choices = viewModel.getMealSummaries().stream()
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

        if (date.isAfter(LocalDate.now())) {
            messageLabel.setText(
                    "Please select today or a past date."
            );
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
        plannedPanel.setEditingEnabled(selectedDate.equals(LocalDate.now()));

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

        for (MealSummaryData meal : viewModel.getMealSummaries()) {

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

        nextButton.setEnabled(
                selectedDate.isBefore(LocalDate.now())
        );
    }

    /**
     * Reloads the summary for the currently selected date.
     */
    public void refreshSummary() {

        loadDate(selectedDate);
    }
}
