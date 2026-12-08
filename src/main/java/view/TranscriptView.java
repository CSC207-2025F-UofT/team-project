package view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import interface_adapter.transcript.TranscriptState;
import interface_adapter.transcript.TranscriptViewModel;

/** Displays the day summaries and event history for one run. */
public final class TranscriptView extends JPanel implements PropertyChangeListener {
    private final TranscriptViewModel viewModel;
    private final JLabel title = Theme.heading("Transcript");
    private final JLabel grade = Theme.label(" ");
    private final JLabel error = Theme.errorLabel();
    private final JLabel hint = Theme.note("Double-click a day to read everything that happened.");
    private final DefaultTableModel rows = new DefaultTableModel(
            new String[]{"Day", "Weather", "Energy", "Sanity", "Academic", "Money", "What happened"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(rows);
    private final JButton back = Theme.primaryButton("Back to menu");

    public TranscriptView(TranscriptViewModel viewModel) {
        this.viewModel = viewModel;
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BACKGROUND);
        setBorder(Theme.padding(Theme.PADDING));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.WEST);
        top.add(hint, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);
        add(Theme.scrollPane(table), BorderLayout.CENTER);
        Theme.styleTable(table);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] widths = {50, 170, 70, 70, 85, 70, 620};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && event.getButton() == MouseEvent.BUTTON1) {
                    int row = table.rowAtPoint(event.getPoint());
                    if (row >= 0 && row < viewModel.getState().dayDetails().size()) {
                        new DayTranscriptDialog(TranscriptView.this).open(
                                viewModel.getState().dayDetails().get(row));
                    }
                }
            }
        });
        grade.setFont(Theme.BOLD_FONT);
        JPanel footer = new JPanel(new GridLayout(2, 1));
        footer.setOpaque(false);
        footer.add(grade);
        footer.add(error);
        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.add(footer, BorderLayout.CENTER);
        south.add(back, BorderLayout.EAST);
        add(south, BorderLayout.SOUTH);
        viewModel.addPropertyChangeListener(this);
        refresh(viewModel.getState());
    }

    public void addBackAction(Runnable action) { back.addActionListener(event -> action.run()); }

    public String getViewName() { return viewModel.getViewName(); }

    @Override
    public void propertyChange(PropertyChangeEvent event) { refresh(viewModel.getState()); }

    private void refresh(TranscriptState state) {
        rows.setRowCount(0);
        title.setText(state.title());
        grade.setText(state.grade().isEmpty() ? " " : state.grade());
        error.setText(state.errorMessage().isEmpty() ? " " : state.errorMessage());

        for (var row : state.rows()) {
            rows.addRow(new Object[]{row.day(), row.weather(), row.energy(), row.sanity(),
                    row.academic(), row.money(), row.whatHappened()});
        }
    }
}
