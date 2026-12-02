package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;
import java.util.function.Predicate;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import interface_adapter.track_applications.ApplicationRow;
import interface_adapter.track_applications.TrackApplicationsController;
import interface_adapter.track_applications.TrackApplicationsState;
import interface_adapter.track_applications.TrackApplicationsViewModel;
import interface_adapter.track_applications.TrackApplicationsViewModelListener;
import interface_adapter.withdraw_application.WithdrawApplicationController;

/**
 * The View that lists the adopter's applications and their status.
 */
public final class MyApplicationsView extends JPanel implements TrackApplicationsViewModelListener {

    private static final int PADDING = 12;
    private static final int GAP = 8;
    private static final String BLANK = " ";
    private static final String PENDING = "PENDING";

    private final TrackApplicationsViewModel trackApplicationsViewModel;
    private TrackApplicationsController trackApplicationsController;
    private WithdrawApplicationController withdrawApplicationController;
    private Predicate<String> confirmWithdraw = petName -> JOptionPane.showConfirmDialog(this,
            "Withdraw your application for " + petName + "? This cannot be undone.",
            "Withdraw application", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"Pet", "Submitted", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JLabel messageLabel = new JLabel(BLANK);
    private final JLabel noteLabel = new JLabel(BLANK);
    private final JButton withdrawButton = new JButton("Withdraw");
    private List<ApplicationRow> rows;

    /**
     * Creates the view.
     * @param trackApplicationsViewModel the view model this view displays
     */
    public MyApplicationsView(TrackApplicationsViewModel trackApplicationsViewModel) {
        this.trackApplicationsViewModel = trackApplicationsViewModel;
        this.trackApplicationsViewModel.addListener(this);
        this.rows = trackApplicationsViewModel.getState().getRows();

        setLayout(new BorderLayout(GAP, GAP));
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));

        final JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(event -> refresh());
        withdrawButton.setToolTipText("Withdraw the selected application while it is still pending");
        withdrawButton.setEnabled(false);
        withdrawButton.addActionListener(event -> withdrawSelected());
        final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, GAP, 0));
        buttons.add(withdrawButton);
        buttons.add(refreshButton);
        final JPanel top = new JPanel(new BorderLayout());
        top.add(new JLabel("My Applications"), BorderLayout.WEST);
        top.add(buttons, BorderLayout.EAST);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(event -> showSelectedApplication());

        final JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(messageLabel, BorderLayout.NORTH);
        bottom.add(noteLabel, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        // Load the latest applications every time the screen is opened.
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent event) {
                refresh();
            }
        });
    }

    /**
     * Asks for the current adopter's applications again.
     */
    public void refresh() {
        if (trackApplicationsController == null) {
            return;
        }
        trackApplicationsController.execute(trackApplicationsViewModel.getState().getAdopterId());
    }

    private ApplicationRow selectedRow() {
        final int selected = table.getSelectedRow();
        if (selected >= 0 && selected < rows.size()) {
            return rows.get(selected);
        }
        return null;
    }

    private void showSelectedApplication() {
        final ApplicationRow row = selectedRow();
        if (row == null) {
            noteLabel.setText(BLANK);
            withdrawButton.setEnabled(false);
        } else {
            noteLabel.setText("Shelter's note: " + row.getAdminNote());
            withdrawButton.setEnabled(withdrawApplicationController != null && PENDING.equals(row.getStatus()));
        }
    }

    private void withdrawSelected() {
        final ApplicationRow row = selectedRow();
        if (row == null || withdrawApplicationController == null || !confirmWithdraw.test(row.getPetName())) {
            return;
        }
        withdrawApplicationController.execute(row.getApplicationId(),
                trackApplicationsViewModel.getState().getAdopterId());
    }

    @Override
    public void stateChanged() {
        final TrackApplicationsState state = trackApplicationsViewModel.getState();
        rows = state.getRows();
        tableModel.setRowCount(0);
        for (ApplicationRow row : rows) {
            tableModel.addRow(new Object[] {row.getPetName(), row.getSubmittedAt(), row.getStatus()});
        }
        messageLabel.setText(state.getMessage());
        noteLabel.setText(BLANK);
        withdrawButton.setEnabled(false);
    }

    public String getViewName() {
        return TrackApplicationsViewModel.VIEW_NAME;
    }

    public void setTrackApplicationsController(TrackApplicationsController trackApplicationsController) {
        this.trackApplicationsController = trackApplicationsController;
    }

    public void setWithdrawApplicationController(WithdrawApplicationController withdrawApplicationController) {
        this.withdrawApplicationController = withdrawApplicationController;
    }

    /**
     * Replaces the "are you sure?" dialog, so tests can answer it.
     * @param confirmWithdraw receives the pet's name and returns true to go ahead
     */
    void setConfirmWithdraw(Predicate<String> confirmWithdraw) {
        this.confirmWithdraw = confirmWithdraw;
    }
}
