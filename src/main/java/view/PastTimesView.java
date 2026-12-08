package view;

import entity.PuzzleType;
import interface_adapter.past_times.PastTimesController;
import interface_adapter.past_times.PastTimesState;
import interface_adapter.past_times.PastTimesViewModel;
import interface_adapter.past_times.PastTimesViewModelListener;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.data.category.DefaultCategoryDataset;
import use_case.view_past_times.DateRange;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Shows the user's past times as a histogram (solve time vs. solve date) or a table,
 * filtered by puzzle type and date range.
 */
public class PastTimesView extends JPanel implements PastTimesViewModelListener {
    private static final String HISTOGRAM_CARD = "histogram";
    private static final String LIST_CARD = "list";
    private static final String SERIES_KEY = "Solve time";

    private final PastTimesController controller;

    private final JComboBox<PuzzleType> puzzleTypeBox = new JComboBox<>(PuzzleType.values());
    private final JComboBox<DateRange> dateRangeBox = new JComboBox<>(DateRange.values());
    private final JLabel statusLabel = new JLabel(" ");
    /** True while onStateChanged updates the dropdowns, so that doesn't trigger another request */
    private boolean updatingFilters = false;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final DefaultCategoryDataset dataset = new DefaultCategoryDataset();
    private final DefaultTableModel tableModel =
            new DefaultTableModel(new Object[]{"Date", "Time", "Scramble"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    public PastTimesView(PastTimesViewModel viewModel, PastTimesController controller) {
        this.controller = controller;
        viewModel.addListener(this);

        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        puzzleTypeBox.setSelectedItem(PuzzleType.THREE);
        dateRangeBox.setSelectedItem(DateRange.ALL_TIME);
        puzzleTypeBox.addActionListener(e -> requestPastTimes());
        dateRangeBox.addActionListener(e -> requestPastTimes());

        JButton histogramButton = new JButton("View Histogram");
        JButton listButton = new JButton("View List");
        JButton backButton = new JButton("Back");
        histogramButton.addActionListener(e -> cardLayout.show(cards, HISTOGRAM_CARD));
        listButton.addActionListener(e -> cardLayout.show(cards, LIST_CARD));
        backButton.addActionListener(e -> controller.switchToLoggedInView());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(backButton);
        controls.add(new JLabel("Solve type:"));
        controls.add(puzzleTypeBox);
        controls.add(new JLabel("Date range:"));
        controls.add(dateRangeBox);
        controls.add(histogramButton);
        controls.add(listButton);
        add(controls, BorderLayout.NORTH);

        JFreeChart chart = ChartFactory.createBarChart("", "Solve Date", "Time (s)", dataset);
        chart.removeLegend();
        chart.getCategoryPlot().getDomainAxis().setCategoryLabelPositions(CategoryLabelPositions.UP_45);
        cards.add(new ChartPanel(chart), HISTOGRAM_CARD);
        cards.add(new JScrollPane(new JTable(tableModel)), LIST_CARD);
        add(cards, BorderLayout.CENTER);

        add(statusLabel, BorderLayout.SOUTH);
    }

    private void requestPastTimes() {
        if (updatingFilters) {
            return;
        }
        controller.execute((PuzzleType) puzzleTypeBox.getSelectedItem(),
                (DateRange) dateRangeBox.getSelectedItem());
    }

    @Override
    public void onStateChanged(PastTimesState state) {
        updatingFilters = true;
        puzzleTypeBox.setSelectedItem(state.getPuzzleType());
        dateRangeBox.setSelectedItem(state.getDateRange());
        updatingFilters = false;

        dataset.clear();
        tableModel.setRowCount(0);
        for (PastTimesState.Row row : state.getRows()) {
            dataset.addValue(row.getSeconds(), SERIES_KEY, row.getDateText());
            tableModel.addRow(new Object[]{row.getDateText(), row.getTimeText(), row.getScrambleText()});
        }

        if (!state.getErrorMsg().isEmpty()) {
            statusLabel.setText(state.getErrorMsg());
        } else if (state.getRows().isEmpty()) {
            statusLabel.setText("No solves in this range.");
        } else {
            statusLabel.setText(" ");
        }
    }
}
