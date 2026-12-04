package view;

import interface_adapter.browse.BrowseController;
import interface_adapter.browse.BrowseState;
import interface_adapter.browse.BrowseViewModel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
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

    private final JButton refreshButton =
            new JButton("Refresh");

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
        header.add(refreshButton);

        JPanel quizzesPanel =
                new JPanel(new BorderLayout());

        quizzesPanel.add(
                new JScrollPane(quizTable),
                BorderLayout.CENTER);

        quizzesPanel.add(
                playButton,
                BorderLayout.SOUTH);

        JPanel historyPanel =
                new JPanel(new BorderLayout());

        historyPanel.add(
                new JScrollPane(attemptTable),
                BorderLayout.CENTER);

        historyPanel.add(
                resultsButton,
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

        refreshButton.addActionListener(event -> {
            if (controller != null) {
                controller.refresh();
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
