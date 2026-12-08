package view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import interface_adapter.transcript.PastRunRow;
import interface_adapter.transcript.PastRunsViewModel;
import interface_adapter.transcript.ViewTranscriptController;

/** Selects an archived run and opens its transcript. */
public final class PastRunsDialog {
    private final Component owner;
    private final ViewTranscriptController controller;
    private final PastRunsViewModel viewModel;
    private final DefaultTableModel rows = new DefaultTableModel(
            new String[]{"Result", "Days", "Academic", "Grade"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(rows);
    private final JButton view = Theme.primaryButton("View transcript");
    private final JLabel status = Theme.errorLabel();
    private JDialog dialog;
    private List<PastRunRow> runs = List.of();

    public PastRunsDialog(Component owner, ViewTranscriptController controller,
                          PastRunsViewModel viewModel) {
        this.owner = owner;
        this.controller = controller;
        this.viewModel = viewModel;
        viewModel.addPropertyChangeListener(event -> refresh());
        table.getSelectionModel().addListSelectionListener(event -> refreshControls());
        view.addActionListener(event -> {
            PastRunRow selected = selected();
            if (selected != null) {
                close();
                controller.view(selected.runId());
            }
        });
    }

    public void open() {
        if (dialog == null) {
            dialog = new JDialog(javax.swing.SwingUtilities.getWindowAncestor(owner),
                    "Past Runs", java.awt.Dialog.ModalityType.APPLICATION_MODAL);
            JPanel content = new JPanel(new BorderLayout(0, 12));
            content.setBackground(Theme.BACKGROUND);
            content.setBorder(Theme.padding(Theme.PADDING));
            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            top.add(Theme.heading("Past Runs"), BorderLayout.WEST);
            top.add(status, BorderLayout.EAST);
            content.add(top, BorderLayout.NORTH);
            Theme.styleTable(table);
            content.add(Theme.scrollPane(table), BorderLayout.CENTER);
            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.GAP, 0));
            buttons.setOpaque(false);
            JButton close = Theme.button("Close");
            close.addActionListener(event -> close());
            buttons.add(close);
            buttons.add(view);
            content.add(buttons, BorderLayout.SOUTH);
            dialog.setContentPane(content);
            dialog.setSize(560, 360);
            dialog.setLocationRelativeTo(owner);
        }
        controller.listPastRuns();
        refresh();
        dialog.setVisible(true);
    }

    private void refresh() {
        rows.setRowCount(0);
        runs = viewModel.getState().runs();
        status.setText(viewModel.getState().errorMessage().isEmpty()
                ? " " : viewModel.getState().errorMessage());
        for (PastRunRow run : runs) {
            rows.addRow(new Object[]{run.result(), run.days(), run.academic(), run.grade()});
        }
        refreshControls();
    }

    private void refreshControls() {
        view.setEnabled(selected() != null);
    }

    private PastRunRow selected() {
        int index = table.getSelectedRow();
        return index >= 0 && index < runs.size() ? runs.get(index) : null;
    }

    private void close() {
        if (dialog != null) {
            dialog.dispose();
            dialog = null;
        }
    }
}
