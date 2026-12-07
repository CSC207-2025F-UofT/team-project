package view;

import interface_adapter.browse_diet_history.BrowseDietHistoryController;
import interface_adapter.browse_diet_history.BrowseDietHistoryViewModel;
import interface_adapter.browse_diet_history.BrowseDietHistoryViewModel.DailyChartData;
import interface_adapter.browse_diet_history.BrowseDietHistoryViewModel.Nutrient;
import view.components.NutritionBarChartPanel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.JSpinner;
import javax.swing.AbstractSpinnerModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Read-only weekly nutritional history view.
 *
 * Allows users to browse calendar weeks and compare
 * planned and actual nutritional intake.
 */
public final class DietHistoryView extends JPanel
        implements PropertyChangeListener {

    private static final Color BORDER_COLOR =
            new Color(220, 225, 230);

    private static final Color SECONDARY_TEXT =
            new Color(100, 116, 139);

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM d", Locale.US);

    private final BrowseDietHistoryController controller;
    private final BrowseDietHistoryViewModel viewModel;

    private final JLabel plannedValue = new JLabel("N/A");
    private final JLabel actualValue = new JLabel("N/A");
    private final JLabel percentageValue = new JLabel("N/A");

    private final JLabel weekStatus = new JLabel();
    private final JLabel recordCount = new JLabel();
    private final JLabel statusMessage = new JLabel(" ");

    private final JButton previousButton = new JButton("<");
    private final JButton nextButton = new JButton(">");

    private final NutritionBarChartPanel chartPanel =
            new NutritionBarChartPanel();

    private final WeekSpinnerModel weekModel =
            new WeekSpinnerModel();

    private final JSpinner weekSpinner =
            new JSpinner(weekModel);

    private final JSpinner.DefaultEditor weekEditor =
            new JSpinner.DefaultEditor(weekSpinner);

    public DietHistoryView(
            BrowseDietHistoryController controller,
            BrowseDietHistoryViewModel viewModel) {

        this.controller = Objects.requireNonNull(controller);
        this.viewModel = Objects.requireNonNull(viewModel);

        setLayout(new BorderLayout(0, 15));

        setBorder(BorderFactory.createEmptyBorder(
                20, 25, 20, 25));

        buildInterface();

        viewModel.addPropertyChangeListener(this);

        refreshHistory();
    }

    private void buildInterface() {

        JPanel upperPanel = new JPanel();

        upperPanel.setLayout(
                new BoxLayout(upperPanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Diet History");

        title.setFont(title.getFont().deriveFont(
                Font.BOLD, 26f));

        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        upperPanel.add(title);
        upperPanel.add(Box.createVerticalStrut(15));
        upperPanel.add(createWeekNavigation());
        upperPanel.add(Box.createVerticalStrut(8));
        upperPanel.add(createWeekInformation());
        upperPanel.add(Box.createVerticalStrut(15));
        upperPanel.add(createStatisticsPanel());

        add(upperPanel, BorderLayout.NORTH);
        add(createChartSection(), BorderLayout.CENTER);

        statusMessage.setForeground(SECONDARY_TEXT);

        add(statusMessage, BorderLayout.SOUTH);
    }

    private JPanel createWeekNavigation() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 0));

        weekSpinner.setEditor(weekEditor);

        weekEditor.getTextField().setEditable(false);
        weekEditor.getTextField().setHorizontalAlignment(
                SwingConstants.CENTER);

        weekSpinner.setPreferredSize(
                new Dimension(280, 32));

        updateWeekLabel();

        previousButton.setToolTipText("Previous week");
        nextButton.setToolTipText("Next week");

        previousButton.addActionListener(
                event -> weekModel.setValue(
                        weekModel.getPreviousValue()));

        nextButton.addActionListener(event -> {

            Object nextWeek = weekModel.getNextValue();

            if (nextWeek != null) {
                weekModel.setValue(nextWeek);
            }
        });

        weekSpinner.addChangeListener(event -> {

            updateWeekLabel();
            refreshHistory();
        });

        panel.add(previousButton);
        panel.add(weekSpinner);
        panel.add(nextButton);

        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        return panel;
    }

    private JPanel createWeekInformation() {

        JPanel panel = new JPanel(new BorderLayout());

        weekStatus.setForeground(SECONDARY_TEXT);
        recordCount.setForeground(SECONDARY_TEXT);

        panel.add(weekStatus, BorderLayout.WEST);
        panel.add(recordCount, BorderLayout.EAST);

        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        return panel;
    }

    private JPanel createStatisticsPanel() {

        JPanel panel = new JPanel(
                new GridLayout(1, 3, 12, 0));

        panel.add(createStatisticCard(
                "Avg. planned calories",
                plannedValue,
                "kcal/day"));

        panel.add(createStatisticCard(
                "Avg. actual calories",
                actualValue,
                "kcal/day"));

        panel.add(createStatisticCard(
                "Actual / Planned",
                percentageValue,
                "Calorie intake ratio"));

        plannedValue.setToolTipText(
                "Average calories across days containing planned food.");

        actualValue.setToolTipText(
                "Average calories across days containing recorded food.");

        percentageValue.setToolTipText(
                "Actual divided by planned calories on comparable dates only.");

        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        return panel;
    }

    private JPanel createStatisticCard(
            String title,
            JLabel value,
            String description) {

        JPanel card = new JPanel();

        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(15, 18, 15, 18)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(SECONDARY_TEXT);

        value.setFont(value.getFont().deriveFont(
                Font.BOLD, 30f));

        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setForeground(SECONDARY_TEXT);

        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        value.setAlignmentX(Component.LEFT_ALIGNMENT);
        descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(value);
        card.add(Box.createVerticalStrut(4));
        card.add(descriptionLabel);

        return card;
    }

    private JPanel createChartSection() {

        JPanel panel = new JPanel(
                new BorderLayout(0, 12));

        panel.setBackground(Color.WHITE);

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(15, 15, 10, 15)));

        JPanel heading = new JPanel(
                new BorderLayout(0, 10));

        heading.setOpaque(false);

        JLabel title = new JLabel(
                "Daily Nutrition Comparison");

        title.setFont(title.getFont().deriveFont(
                Font.BOLD, 17f));

        heading.add(title, BorderLayout.NORTH);
        heading.add(createNutrientSelector(), BorderLayout.CENTER);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(chartPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createNutrientSelector() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0));

        panel.setOpaque(false);

        ButtonGroup group = new ButtonGroup();

        for (Nutrient nutrient : Nutrient.values()) {

            JToggleButton button = new JToggleButton(
                    nutrient.getLabel());

            button.setSelected(nutrient == Nutrient.CALORIES);

            button.addActionListener(
                    event -> chartPanel.setNutrient(nutrient));

            group.add(button);
            panel.add(button);
        }

        return panel;
    }

    /**
     * Reloads the currently selected week from the shared repository.
     * Called when the user returns to the Diet History tab.
     */
    public void refreshHistory() {

        LocalDate selectedWeek =
                (LocalDate) weekModel.getValue();

        LocalDate currentWeek = getCurrentWeekStart();

        updateWeekLabel();

        nextButton.setEnabled(
                selectedWeek.isBefore(currentWeek));

        weekStatus.setText(
                selectedWeek.equals(currentWeek)
                        ? "Current Week"
                        : "Historical Week");

        controller.execute(selectedWeek);
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {

        if (!BrowseDietHistoryViewModel.STATE_PROPERTY
                .equals(event.getPropertyName())) {
            return;
        }

        if (SwingUtilities.isEventDispatchThread()) {
            renderState();
        } else {
            SwingUtilities.invokeLater(this::renderState);
        }
    }

    private void renderState() {

        plannedValue.setText(
                viewModel.getAveragePlannedCalories());

        actualValue.setText(
                viewModel.getAverageActualCalories());

        percentageValue.setText(
                viewModel.getCalorieIntakePercentage());

        List<DailyChartData> records =
                viewModel.getDailyChartData();

        chartPanel.setChartData(records);

        if (viewModel.hasError()) {

            recordCount.setText("");

            statusMessage.setForeground(new Color(185, 28, 28));

            statusMessage.setText(
                    viewModel.getErrorMessage());

            return;
        }

        long recordedDays = records.stream()
                .filter(DailyChartData::hasActualData)
                .count();

        recordCount.setText(
                recordedDays + "/7 days recorded");

        statusMessage.setForeground(SECONDARY_TEXT);

        if (records.stream().noneMatch(
                record -> record.hasPlannedData()
                        || record.hasActualData())) {

            statusMessage.setText(
                    "No nutritional data available for the selected week.");

        } else {

            statusMessage.setText(records.stream().anyMatch(DailyChartData::hasPartialNutrition)
                    ? "Incomplete nutrients are omitted from charts. Partial calories are excluded from averages."
                    : "Missing records are excluded from weekly averages.");
        }
    }

    private void updateWeekLabel() {

        LocalDate start =
                (LocalDate) weekModel.getValue();

        LocalDate end = start.plusDays(6);

        String startText = start.format(DATE_FORMAT);

        if (start.getYear() != end.getYear()) {
            startText += ", " + start.getYear();
        }

        String label = startText
                + " - "
                + end.format(DATE_FORMAT)
                + ", "
                + end.getYear();

        weekEditor.getTextField().setText(label);
    }

    private static LocalDate getCurrentWeekStart() {

        return LocalDate.now().with(
                TemporalAdjusters.previousOrSame(
                        DayOfWeek.SUNDAY));
    }

    /**
     * Spinner model that moves in complete Sunday-to-Saturday weeks.
     */
    private static final class WeekSpinnerModel
            extends AbstractSpinnerModel {

        private LocalDate weekStart = getCurrentWeekStart();

        @Override
        public Object getValue() {
            return weekStart;
        }

        @Override
        public void setValue(Object value) {

            if (!(value instanceof LocalDate)) {
                return;
            }

            LocalDate selected = (LocalDate) value;

            if (selected.getDayOfWeek() != DayOfWeek.SUNDAY
                    || selected.isAfter(getCurrentWeekStart())) {
                return;
            }

            if (!selected.equals(weekStart)) {
                weekStart = selected;
                fireStateChanged();
            }
        }

        @Override
        public Object getNextValue() {

            LocalDate next = weekStart.plusWeeks(1);

            return next.isAfter(getCurrentWeekStart())
                    ? null : next;
        }

        @Override
        public Object getPreviousValue() {
            return weekStart.minusWeeks(1);
        }
    }
}
