package view;

import interface_adapter.daily_summary.DailySummaryController;
import interface_adapter.daily_summary.DailySummaryViewModel;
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
