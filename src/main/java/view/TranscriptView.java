package view;

import interface_adapter.transcript.TranscriptState;
import interface_adapter.transcript.TranscriptViewModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Displays the day summaries and event history for one run. */
public final class TranscriptView extends JPanel implements PropertyChangeListener {
    private final TranscriptViewModel viewModel;
    private final JLabel title = new JLabel("Transcript", SwingConstants.CENTER);
    private final JLabel grade = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel error = new JLabel(" ", SwingConstants.CENTER);
    private final DefaultTableModel rows = new DefaultTableModel(
            new String[]{"Day", "Weather", "Energy", "Sanity", "Academic", "Money", "What happened"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(rows);
    private final JButton back = new JButton("Back to menu");

    public TranscriptView(TranscriptViewModel viewModel) {
        this.viewModel = viewModel;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        title.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        add(title, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] widths = {45, 65, 70, 70, 85, 70, 620};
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
        JPanel footer = new JPanel(new GridLayout(2, 1));
        footer.add(grade);
        footer.add(error);
        JPanel actions = new JPanel(new FlowLayout());
        actions.add(back);
        JPanel south = new JPanel(new BorderLayout());
        south.add(footer, BorderLayout.CENTER);
        south.add(actions, BorderLayout.SOUTH);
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
        error.setForeground(java.awt.Color.RED);

        for (var row : state.rows()) {
            rows.addRow(new Object[]{row.day(), row.weather(), row.energy(), row.sanity(),
                    row.academic(), row.money(), row.whatHappened()});
        }
    }
}
