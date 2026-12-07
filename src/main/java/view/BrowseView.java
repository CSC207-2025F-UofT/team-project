package view;

import interface_adapter.browse.BrowseController;
import interface_adapter.browse.BrowseState;
import interface_adapter.browse.BrowseViewModel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.table.JTableHeader;
import javax.swing.table.DefaultTableCellRenderer;
import java.util.Comparator;


import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.function.Consumer;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class BrowseView extends JPanel
        implements PropertyChangeListener {

    private final BrowseViewModel viewModel;

    private BrowseController controller;

    private Consumer<String> playAction;
    private Consumer<String> resultsAction;
    private Runnable createAction;

    private final DefaultTableModel quizTableModel =
            createTableModel(
                    "Quiz Name",
                    "Questions",
                    "Created"
            );

    /**
     * Enables sorting by column headers in the quiz
     * and attempt history tables.
     */
    private void configureTableSorting() {

        TableRowSorter<DefaultTableModel> quizSorter =
                new TableRowSorter<>(quizTableModel);

        // Sort quiz names alphabetically.
        quizSorter.setComparator(0,
                String.CASE_INSENSITIVE_ORDER);

        // Sort question counts numerically.
        quizSorter.setComparator(1,
                Comparator.comparingInt(
                        (String value) -> Integer.parseInt(value)));

        // Sort creation dates chronologically.
        quizSorter.setComparator(2,
                Comparator.<String>naturalOrder());

        // Sort by one column at a time.
        quizSorter.setMaxSortKeys(1);

        quizTable.setRowSorter(quizSorter);
        configureTableHeader(quizTable);

        TableRowSorter<DefaultTableModel> attemptSorter =
                new TableRowSorter<>(attemptTableModel);

        // Sort quiz names alphabetically.
        attemptSorter.setComparator(0,
                String.CASE_INSENSITIVE_ORDER);

        // Sort scores by the proportion of correct answers.
        attemptSorter.setComparator(1,
                Comparator.comparingDouble(
                        BrowseView::scoreFraction));

        // Sort completion dates chronologically.
        attemptSorter.setComparator(2,
                Comparator.<String>naturalOrder());

        // Sort by one column at a time.
        attemptSorter.setMaxSortKeys(1);

        attemptTable.setRowSorter(attemptSorter);
        configureTableHeader(attemptTable);

        // Display saved quizzes alphabetically by default.
        quizSorter.setSortKeys(List.of(
                new RowSorter.SortKey(0, SortOrder.ASCENDING)
        ));

        // Display the most recent attempts first by default.
        attemptSorter.setSortKeys(List.of(
                new RowSorter.SortKey(2, SortOrder.DESCENDING)
        ));
    }


    /**
     * Configures the table headers for sorting.
     * Prevents accidental column resizing and reordering,
     * and displays the current sorting direction.
     *
     * Overrides Swing's default multi-click behaviour so
     * every individual left click changes the sorting order.
     *
     * @param table the table whose headers are configured
     */
    private void configureTableHeader(JTable table) {

        JTableHeader header = new JTableHeader(table.getColumnModel()) {

            @Override
            protected void processMouseEvent(MouseEvent event) {

                // Handle every left click instead of ignoring
                // even-numbered clicks in a multi-click sequence.
                if (event.getID() == MouseEvent.MOUSE_CLICKED
                        && SwingUtilities.isLeftMouseButton(event)
                        && isEnabled()
                        && !event.isPopupTrigger()) {

                    int column = columnAtPoint(event.getPoint());

                    if (column != -1 && table.getRowSorter() != null) {

                        int modelColumn =
                                table.convertColumnIndexToModel(column);

                        table.getRowSorter().toggleSortOrder(modelColumn);
                    }

                    // Prevent Swing's default handler from sorting again.
                    event.consume();
                    return;
                }

                super.processMouseEvent(event);
            }
        };

        table.setTableHeader(header);

        // Prevent accidental dragging and resizing.
        header.setReorderingAllowed(false);
        header.setResizingAllowed(false);

        header.setToolTipText(
                "Click a column header to change the sorting order.");

        DefaultTableCellRenderer renderer =
                new DefaultTableCellRenderer();

        header.setDefaultRenderer(
                (t, value, isSelected, hasFocus, row, column) -> {

                    int modelColumn =
                            t.convertColumnIndexToModel(column);

                    // Display an indicator even when the column is unsorted.
                    String arrow = " ↕";

                    for (RowSorter.SortKey key :
                            t.getRowSorter().getSortKeys()) {

                        if (key.getColumn() == modelColumn) {

                            if (key.getSortOrder() == SortOrder.ASCENDING) {
                                arrow = " ▲";
                            } else if (key.getSortOrder() == SortOrder.DESCENDING) {
                                arrow = " ▼";
                            }

                            break;
                        }
                    }

                    renderer.getTableCellRendererComponent(
                            t, value + arrow, false, false, row, column);

                    renderer.setFont(header.getFont());
                    renderer.setForeground(header.getForeground());
                    renderer.setBackground(header.getBackground());
                    renderer.setHorizontalAlignment(SwingConstants.LEFT);
                    renderer.setBorder(
                            UIManager.getBorder("TableHeader.cellBorder"));

                    return renderer;
                });

        // Update the indicators whenever the sorting order changes.
        table.getRowSorter().addRowSorterListener(
                event -> header.repaint());
    }

    /**
     * Converts a displayed score such as "8/10"
     * into a fraction for numerical comparison.
     *
     * @param score the displayed attempt score
     * @return the proportion of correct answers
     */
    private static double scoreFraction(String score) {
        String[] parts = score.split("/");

        double correct = Double.parseDouble(parts[0]);
        double total = Double.parseDouble(parts[1]);

        return total == 0 ? 0.0 : correct / total;
    }
    private final DefaultTableModel attemptTableModel =
            createTableModel(
                    "Quiz Name",
                    "Score",
                    "Completed"
            );

    private final JTable quizTable =
            new JTable(quizTableModel);

    private final JTable attemptTable =
            new JTable(attemptTableModel);

    private final JButton playButton =
            new JButton("Play Selected Quiz");

    private final JButton resultsButton =
            new JButton("View Results");

    private final JButton createButton =
            new JButton("Create Quiz");

    private final JButton clearQuizzesButton =
            new JButton("Clear Saved Quizzes");

    private final JButton clearHistoryButton =
            new JButton("Clear History");

    private final JLabel statusLabel = new JLabel();

    public BrowseView(BrowseViewModel viewModel) {

        this.viewModel = viewModel;

        setLayout(new BorderLayout(10, 10));

        setBorder(BorderFactory.createEmptyBorder(
                10, 10, 10, 10));

        viewModel.addPropertyChangeListener(this);

        quizTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        attemptTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        configureTableSorting();


        quizTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()
                    && quizTable.getSelectedRow() != -1) {
                updateStatusLabel(viewModel.getState());
            }
        });

        attemptTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()
                    && attemptTable.getSelectedRow() != -1) {
                updateStatusLabel(viewModel.getState());
            }
        });

        JPanel header = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        header.add(new JLabel("Trivia Studio"));
        header.add(createButton);

        JPanel quizzesPanel =
                new JPanel(new BorderLayout());

        quizzesPanel.add(
                new JScrollPane(quizTable),
                BorderLayout.CENTER);

        // Actions available for saved quizzes.
        JPanel quizActions = new JPanel(
                new FlowLayout(FlowLayout.CENTER));

        quizActions.add(playButton);
        quizActions.add(clearQuizzesButton);

        quizzesPanel.add(
                quizActions,
                BorderLayout.SOUTH);

        JPanel historyPanel =
                new JPanel(new BorderLayout());

        historyPanel.add(
                new JScrollPane(attemptTable),
                BorderLayout.CENTER);

        // Actions available for previous attempts.
        JPanel historyActions = new JPanel(
                new FlowLayout(FlowLayout.CENTER));

        historyActions.add(resultsButton);
        historyActions.add(clearHistoryButton);

        historyPanel.add(
                historyActions,
                BorderLayout.SOUTH);

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("My Quizzes", quizzesPanel);
        tabs.addTab("Attempt History", historyPanel);

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        // Disabled until the other use cases
        // are connected in AppBuilder.
        playButton.setEnabled(false);
        resultsButton.setEnabled(false);
        createButton.setEnabled(false);

        // Require confirmation before permanently deleting quizzes.
        clearQuizzesButton.addActionListener(event -> {
            if (controller != null && confirmClear(
                    "Clear Saved Quizzes",
                    "Delete all saved quizzes?\n"
                            + "Your attempt history will be kept.\n"
                            + "This action cannot be undone.")) {

                controller.clearQuizzes();
            }
        });

// Require confirmation before permanently deleting attempts.
        clearHistoryButton.addActionListener(event -> {
            if (controller != null && confirmClear(
                    "Clear History",
                    "Delete all previous attempts?\n"
                            + "Your saved quizzes will be kept.\n"
                            + "This action cannot be undone.")) {

                controller.clearHistory();
            }
        });

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent event) {
                if (controller != null) {
                    controller.refresh();
                }
            }
        });

        playButton.addActionListener(event ->
                openSelected(
                        quizTable,
                        viewModel.getState().getQuizzes(),
                        playAction
                )
        );

        resultsButton.addActionListener(event ->
                openSelected(
                        attemptTable,
                        viewModel.getState().getAttempts(),
                        resultsAction
                )
        );

        createButton.addActionListener(event -> {
            if (createAction != null) {
                createAction.run();
            }
        });

        showState(viewModel.getState());
    }

    /**
     * Asks the user to confirm a permanent deletion.
     * Closing the dialog or selecting No cancels the action.
     *
     * @param title the dialog title
     * @param message the confirmation message
     * @return true if the user confirms deletion
     */
    private boolean confirmClear(String title, String message) {

        final int answer = JOptionPane.showConfirmDialog(
                this,
                message,
                title,
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        return answer == JOptionPane.YES_OPTION;
    }

    private static DefaultTableModel createTableModel(
            String... columns) {

        return new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(
                    int row, int column) {
                return false;
            }
        };
    }

    private void openSelected(
            JTable table,
            List<BrowseState.Row> rows,
            Consumer<String> action) {

        int selected = table.getSelectedRow();

        if (selected == -1) {
            statusLabel.setText(
                    "Please select an item first.");
            return;
        }

        int modelRow =
                table.convertRowIndexToModel(selected);

        if (action != null) {
            action.accept(rows.get(modelRow).id);
        }
    }

    private void showState(BrowseState state) {

        quizTableModel.setRowCount(0);
        attemptTableModel.setRowCount(0);

        for (BrowseState.Row row : state.getQuizzes()) {
            quizTableModel.addRow(new Object[]{
                    row.name, row.detail, row.date
            });
        }

        for (BrowseState.Row row : state.getAttempts()) {
            attemptTableModel.addRow(new Object[]{
                    row.name, row.detail, row.date
            });
        }

        // Disable deletion when the corresponding list is empty.
        clearQuizzesButton.setEnabled(
                !state.getQuizzes().isEmpty());

        clearHistoryButton.setEnabled(
                !state.getAttempts().isEmpty());

        updateStatusLabel(state);
    }


    private void updateStatusLabel(BrowseState state) {
        if (!state.getErrorMessage().isEmpty()) {
            statusLabel.setText(state.getErrorMessage());
        } else {
            statusLabel.setText(
                    state.getQuizzes().size()
                            + " saved quizzes | "
                            + state.getAttempts().size()
                            + " previous attempts"
            );
        }
    }


    @Override
    public void propertyChange(
            PropertyChangeEvent event) {

        showState(viewModel.getState());
    }

    public String getViewName() {
        return viewModel.getViewName();
    }

    public void setBrowseController(
            BrowseController controller) {
        this.controller = controller;
    }

    public void setPlayAction(
            Consumer<String> action) {
        this.playAction = action;
        playButton.setEnabled(action != null);
    }

    public void setResultsAction(
            Consumer<String> action) {
        this.resultsAction = action;
        resultsButton.setEnabled(action != null);
    }

    public void setCreateAction(Runnable action) {
        this.createAction = action;
        createButton.setEnabled(action != null);
    }
}
