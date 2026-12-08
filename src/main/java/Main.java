import dataaccess.FileDataAccessObject;
import dataaccess.GoogleCalendarGateway;
import dataaccess.IcsCalendarGateway;
import interfaceadapters.ViewModel;
import interfaceadapters.editevents.CalenderState;
import interfaceadapters.editevents.Controller;
import interfaceadapters.editevents.Presenter;
import interfaceadapters.importcalendar.ImportCalendarController;
import interfaceadapters.importcalendar.ImportCalendarPresenter;
import interfaceadapters.importcalendar.ImportCalendarState;
import interfaceadapters.managetasks.TaskController;
import interfaceadapters.managetasks.TaskListState;
import interfaceadapters.managetasks.TaskPresenter;
import interfaceadapters.scheduler.SchedulerController;
import interfaceadapters.scheduler.SchedulerPresenter;
import interfaceadapters.scheduler.SchedulerState;
import interfaceadapters.schedulersettings.SchedulerSettingsController;
import interfaceadapters.schedulersettings.SchedulerSettingsPresenter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;
import usecase.editevents.EditEventsInteractor;
import usecase.importcalendar.ImportCalendarInteractor;
import usecase.managetasks.ManageTasksInteractor;
import usecase.scheduler.SchedulerInteractor;
import usecase.schedulersettings.SchedulerSettingsInteractor;
import view.CalenderWeekView;
import view.ImportCalendarView;
import view.SchedulerView;
import view.TaskListView;

/**
 * Starts the Timetable Builder app.
 *
 * <p>This is the outermost layer of Clean Architecture: the only place that knows about every
 * class. It creates the storage, connects each use case's controller, interactor, presenter, view
 * model and view, and lays out the window.
 */
public class  Main {

  /**
   * Opens the app's window.
   *
   * @param args not used
   */
  public static void main(String[] args) {
    Locale.setDefault(Locale.ENGLISH); // English month/day names in the date pickers

    // Swing must be built on its own thread (the Event Dispatch Thread).
    SwingUtilities.invokeLater(() -> {
      JFrame frame = new JFrame("Timetable Builder");
      frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // closing the window ends the program
      frame.setContentPane(buildApp(frame));
      frame.setSize(1600, 760);
      frame.setLocationRelativeTo(null); // centre on the screen
      frame.setVisible(true);
    });
  }

  /**
   * Wires all four use cases and lays out the window.
   *
   * @param owner the main window, so the import pop-up can sit on top of it
   */
  static JPanel buildApp(JFrame owner) {

    // 1. ONE shared storage object: tasks (UC1), events (UC2), the schedule (UC3 and UC4).
    //    Every interactor receives this same object, so what one use case saves,
    //    the others can read. Each interactor only sees it through its own interface.
    FileDataAccessObject storage = new FileDataAccessObject(Path.of("data/storage.json"));

    // 2. Use case 1: to-do list
    ViewModel<TaskListState> taskViewModel = new ViewModel<>(TaskListState.empty());
    TaskController taskController =
        new TaskController(new ManageTasksInteractor(new TaskPresenter(taskViewModel), storage));
    final TaskListView taskView = new TaskListView(taskViewModel, taskController);

    // 3. Use case 2: import calendar (shown later, in a pop-up)
    ViewModel<ImportCalendarState> importViewModel = new ViewModel<>(ImportCalendarState.empty());
    ImportCalendarController importController =
        new ImportCalendarController(
            new ImportCalendarInteractor(
                storage,
                new ImportCalendarPresenter(importViewModel),
                List.of(new IcsCalendarGateway(), new GoogleCalendarGateway())));
    final ImportCalendarView importView = new ImportCalendarView(importViewModel, importController);

    // 4. Use case 3: generate the schedule
    ViewModel<SchedulerState> schedulerViewModel = new ViewModel<>(SchedulerState.empty());
    SchedulerController schedulerController =
        new SchedulerController(
            new SchedulerInteractor(
                storage, storage, storage, storage, new SchedulerPresenter(schedulerViewModel)));
    //    The form's values are remembered between runs: saved after each successful Generate,
    //    loaded below.
    final SchedulerSettingsController schedulerSettingsController =
        new SchedulerSettingsController(
            new SchedulerSettingsInteractor(
                storage, new SchedulerSettingsPresenter(schedulerViewModel)));
    final SchedulerView schedulerView = new SchedulerView(schedulerViewModel, schedulerController);

    // 5. Use case 4: view and edit the schedule on the week calendar
    ViewModel<CalenderState> calendarViewModel = new ViewModel<>(CalenderState.empty());
    Controller calendarController =
        new Controller(
            new EditEventsInteractor(new Presenter(calendarViewModel), storage, storage, storage));
    final CalenderWeekView calendarView =
        new CalenderWeekView(calendarViewModel, calendarController);

    // 6. Keep the screens in sync. This wiring lives here, in the outermost layer,
    //    so no use case has to know about another one.
    //    After a successful Generate, redraw the calendar with the new schedule.
    schedulerViewModel.addPropertyChangeListener(evt -> {
      if (schedulerViewModel.getState().getError() == null && storage.getSchedule() != null) {
        calendarController.viewSchedule();
      }
    });

    //    While the event editor is open, Generate is turned off, since it would replace the focus
    //    blocks being edited. When the editor closes, turn it back on and reload the to-do list
    //    and the imported events, since a saved edit may have renamed a task or moved an event.
    calendarView.addEditorOpenListener(
        open -> {
          schedulerView.setGenerateEnabled(!open);
          if (!open) {
            taskController.loadTasks();
            importController.loadEvents();
          }
        });

    // Populate the views with any previously saved data.
    taskController.loadTasks();
    schedulerSettingsController.loadSettings();
    importController.loadEvents();
    if (storage.getSchedule() != null) {
      calendarController.viewSchedule();
    }

    // 7. Layout: scheduler | calendar | tasks, with draggable dividers between them.
    JSplitPane schedulerAndCalendar =
        new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, schedulerView, calendarView);
    schedulerAndCalendar.setResizeWeight(0.0); // extra width goes to the calendar, not the form

    JSplitPane allThree =
        new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, schedulerAndCalendar, taskView);
    // extra width goes to the left side (the calendar), not the task list
    allThree.setResizeWeight(1.0);

    // 8. Top bar: the import button, clear storage button, and a reminder of what the colours mean
    JButton importButton = new JButton("Import calendar...");
    importButton.addActionListener(e -> showImportDialog(owner, importView));

    JButton clearButton = new JButton("Clear all data");
    clearButton.addActionListener(e -> {
      int choice =
          JOptionPane.showConfirmDialog(
              owner,
              "Clear all saved tasks, imported events, and the schedule?",
              "Clear all data",
              JOptionPane.YES_NO_OPTION);
      if (choice == JOptionPane.YES_OPTION) {
        storage.clearAll();
        taskViewModel.setState(TaskListState.empty());
        importViewModel.setState(ImportCalendarState.empty());
        schedulerViewModel.setState(SchedulerState.empty());
        calendarViewModel.setState(CalenderState.empty());
      }
    });

    JLabel hint =
        new JLabel(
            "<html><font color='#4285F4'>Blue</font> = event, "
                + "<font color='#34A853'>green</font> = focus block. "
                + "Click a block to edit it.</html>");

    JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
    topBar.add(importButton);
    topBar.add(clearButton);
    topBar.add(hint);

    JPanel root = new JPanel(new BorderLayout());
    root.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
    root.add(topBar, BorderLayout.NORTH);
    root.add(allThree, BorderLayout.CENTER);
    return root;
  }

  // The import pop-up is created the first time it's needed, then reused, so it keeps
  // its state (e.g. the imported list) between openings.
  private static JDialog importDialog;

  private static void showImportDialog(JFrame owner, ImportCalendarView importView) {
    if (importDialog == null) {
      importDialog =
          new JDialog(owner, "Import calendar", false); // false = the main window stays usable
      importDialog.add(importView);
      importDialog.setSize(900, 450);
      importDialog.setLocationRelativeTo(owner);
    }
    importDialog.setVisible(true);
  }
}
