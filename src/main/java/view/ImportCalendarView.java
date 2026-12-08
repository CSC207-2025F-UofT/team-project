package view;

import com.github.lgooddatepicker.components.DatePicker;
import interfaceadapters.ViewModel;
import interfaceadapters.importcalendar.EventRow;
import interfaceadapters.importcalendar.ImportCalendarController;
import interfaceadapters.importcalendar.ImportCalendarState;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.LocalDate;
import java.time.LocalDateTime;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 * The calendar import screen (use case 2): buttons to import from an .ics file or Google Calendar,
 * sign out or clear, and a table of the imported events.
 *
 * <p>Google Calendar imports run in the background (with SwingWorker), so the window doesn't freeze
 * while the student logs in.
 */
public class ImportCalendarView extends JPanel implements PropertyChangeListener {
  private static final String[] COLUMNS = {"Title", "Start", "End", "Duration", "Description"};

  private final ViewModel<ImportCalendarState> viewModel;
  private final ImportCalendarController controller;

  private final DefaultTableModel tableModel =
      new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
          return false;
        }
      };

  private final JTable table = new JTable(tableModel);
  private final JLabel autoSaveHintLabel =
      new JLabel("Imported events are saved automatically. You can close this window anytime.");
  private final JButton importButton = new JButton("Import Calendar");
  private final JPopupMenu importMenu = new JPopupMenu();
  private final JMenuItem icsMenuItem = new JMenuItem("Import .ics File");
  private final JMenuItem googleMenuItem = new JMenuItem("Import Google Calendar");
  private final JButton signOutButton = new JButton("Sign Out");
  private final JPopupMenu signOutMenu = new JPopupMenu();
  private final JMenuItem googleSignOutMenuItem = new JMenuItem("Google Calendar");
  private final JButton clearButton = new JButton("Clear Imported Events");
  private final JButton doneButton = new JButton("Done");
  private final JLabel statusLabel = new JLabel();
  private final JLabel errorLabel = new JLabel(" ");

  /**
   * Builds the screen and shows the current state.
   *
   * @param viewModel where the screen's state comes from
   * @param controller where button clicks are sent
   */
  public ImportCalendarView(
      ViewModel<ImportCalendarState> viewModel, ImportCalendarController controller) {
    this.viewModel = viewModel;
    this.controller = controller;

    viewModel.addPropertyChangeListener(this);

    buildLayout();
    connectActions();
    showState(viewModel.getState());
  }

  private void buildLayout() {
    setLayout(new BorderLayout(8, 8));
    setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    autoSaveHintLabel.setForeground(new Color(90, 90, 90));
    add(autoSaveHintLabel, BorderLayout.NORTH);

    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    add(new JScrollPane(table), BorderLayout.CENTER);

    importMenu.add(icsMenuItem);
    importMenu.add(googleMenuItem);

    signOutMenu.add(googleSignOutMenuItem);

    JPanel leftButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
    leftButtons.add(importButton);
    leftButtons.add(clearButton);
    leftButtons.add(signOutButton);

    JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    rightButtons.add(doneButton);

    JPanel buttonRow = new JPanel(new BorderLayout());
    buttonRow.add(leftButtons, BorderLayout.WEST);
    buttonRow.add(rightButtons, BorderLayout.EAST);

    JPanel infoRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
    errorLabel.setForeground(new Color(180, 0, 0));
    infoRow.add(statusLabel);
    infoRow.add(Box.createHorizontalStrut(20));
    infoRow.add(errorLabel);

    JPanel bottom = new JPanel();
    bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
    bottom.add(buttonRow);
    bottom.add(infoRow);
    add(bottom, BorderLayout.SOUTH);
  }

  private void connectActions() {
    importButton.addActionListener(e -> importMenu.show(importButton, 0, importButton.getHeight()));
    icsMenuItem.addActionListener(e -> onImportIcs());
    googleMenuItem.addActionListener(e -> onImportGoogle());
    clearButton.addActionListener(e -> controller.clearCalendar());
    signOutButton.addActionListener(
        e -> signOutMenu.show(signOutButton, 0, signOutButton.getHeight()));
    googleSignOutMenuItem.addActionListener(e -> controller.logoutGoogleCalendar());
    doneButton.addActionListener(e -> closeDialog());
  }

  private void closeDialog() {
    Window window = SwingUtilities.getWindowAncestor(this);
    if (window != null) {
      window.setVisible(false);
    }
  }

  private Boolean askReplaceExisting() {
    if (tableModel.getRowCount() == 0) {
      return false;
    }

    int choice =
        JOptionPane.showConfirmDialog(
            this,
            "Replace existing events?\n"
                + "Yes: Replace existing events\n"
                + "No: Keep existing events and add new ones",
            "Import Options",
            JOptionPane.YES_NO_CANCEL_OPTION);

    if (choice == JOptionPane.YES_OPTION) {
      return true;
    } else if (choice == JOptionPane.NO_OPTION) {
      return false;
    } else {
      return null;
    }
  }

  private void onImportIcs() {
    JFileChooser chooser = new JFileChooser();
    chooser.setFileFilter(new FileNameExtensionFilter("iCalendar files (*.ics)", "ics"));
    int result = chooser.showOpenDialog(this);

    if (result != JFileChooser.APPROVE_OPTION) {
      return;
    }

    Boolean replaceExisting = askReplaceExisting();
    if (replaceExisting == null) {
      return;
    }

    controller.importFromIcsFile(chooser.getSelectedFile().getAbsolutePath(), replaceExisting);
  }

  private void onImportGoogle() {
    LocalDateTime[] range = askDateRange();
    if (range == null) {
      return;
    }
    Boolean replaceExisting = askReplaceExisting();
    if (replaceExisting == null) {
      return;
    }

    statusLabel.setText("Waiting for Google sign-in in browser...");
    errorLabel.setText(" ");

    new SwingWorker<Void, Void>() {
      @Override
      protected Void doInBackground() {
        controller.importFromGoogleCalendar(replaceExisting, range[0], range[1]);
        return null;
      }
    }.execute();
  }

  @Override
  public void propertyChange(PropertyChangeEvent event) {
    SwingUtilities.invokeLater(() -> showState(viewModel.getState()));
  }

  private void showState(ImportCalendarState state) {
    if (state.getErrorMessage() != null) {
      statusLabel.setText(state.getStatusMessage());
      errorLabel.setText(state.getErrorMessage());
      return;
    }

    tableModel.setRowCount(0);
    for (EventRow row : state.getEventRows()) {
      tableModel.addRow(
          new Object[] {
            row.getTitle(),
            row.getStartTime(),
            row.getEndTime(),
            row.getDuration(),
            row.getDescription()
          });
    }

    statusLabel.setText(state.getStatusMessage());
    errorLabel.setText(" ");
  }

  private LocalDateTime[] askDateRange() {
    JPanel panel = new JPanel(new GridLayout(2, 2, 8, 8));
    DatePicker startPicker = new DatePicker();
    DatePicker endPicker = new DatePicker();
    panel.add(new JLabel("Start Date (optional):"));
    panel.add(startPicker);
    panel.add(new JLabel("End Date (optional):"));
    panel.add(endPicker);

    Object[] options = {"Cancel", "OK"};
    int result =
        JOptionPane.showOptionDialog(
            this,
            panel,
            "Select Date Range",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE,
            null,
            options,
            options[1]);

    if (result != 1) {
      return null;
    }

    LocalDate startDate = startPicker.getDate();
    LocalDate endDate = endPicker.getDate();
    if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
      JOptionPane.showMessageDialog(
          this, "End date must be on or after start date.", "Error", JOptionPane.ERROR_MESSAGE);
      return null;
    }

    LocalDateTime start = (startDate != null) ? startDate.atStartOfDay() : null;
    LocalDateTime end = (endDate != null) ? endDate.plusDays(1).atStartOfDay() : null;
    return new LocalDateTime[] {start, end};
  }
}
