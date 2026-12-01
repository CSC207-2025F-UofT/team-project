import data_access.GoogleCalendarGateway;
import data_access.IcsCalendarGateway;
import data_access.InMemoryDataAccessObject;
import interface_adapters.ViewModel;
import interface_adapters.import_calendar.ImportCalendarController;
import interface_adapters.import_calendar.ImportCalendarPresenter;
import interface_adapters.import_calendar.ImportCalendarState;
import interface_adapters.use_case1_manage_tasks.TaskController;
import interface_adapters.use_case1_manage_tasks.TaskListState;
import interface_adapters.use_case1_manage_tasks.TaskPresenter;
import interface_adapters.use_case3_scheduler.SchedulerController;
import interface_adapters.use_case3_scheduler.SchedulerPresenter;
import interface_adapters.use_case3_scheduler.SchedulerState;
import interface_adapters.use_case_4_edit_events.CalenderState;
import interface_adapters.use_case_4_edit_events.Controller;
import interface_adapters.use_case_4_edit_events.Presenter;
import use_case.import_calendar.ImportCalendarInteractor;
import use_case.use_case1_manage_tasks.ManageTasksInteractor;
import use_case.use_case3_scheduler.SchedulerInteractor;
import use_case.use_case4_edit_events.EditEventsInteractor;
import view.CalenderWeekView;
import view.ImportCalendarView;
import view.SchedulerView;
import view.TaskListView;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.util.List;
import java.util.Locale;

public class Main_2 {

  private static final String HINT_TEXT = "<html><font color='#4285F4'>Blue</font> = event, "
      + "<font color='#34A853'>green</font> = focus block. Click a block to edit it.</html>";
  private static final String OUT_OF_DATE_TEXT =
      "Your tasks or calendar changed. Click \"Generate schedule\" to update the schedule.";

  public static void main(String[] args) {
    Locale.setDefault(Locale.ENGLISH);   // English month/day names in the date pickers (from ImportCalendarApp)

    // Swing must be built on its own thread (the Event Dispatch Thread).
    SwingUtilities.invokeLater(() -> {
      JFrame frame = new JFrame("Timetable Builder");
      frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);   // closing the window ends the program
      frame.setContentPane(buildApp());
      frame.setSize(1200, 650);
      frame.setLocationRelativeTo(null);   // centre on the screen
      frame.setVisible(true);
    });
  }

  /** Wires all four use cases and lays out the three tabs. */
  static JTabbedPane buildApp() {

    // 1. ONE shared storage object: tasks (UC1), events (UC2), the schedule (UC3 and UC4).
    //    Every interactor receives this same object, so what one use case saves,
    //    the others can read. Each interactor only sees it through its own interface.
    InMemoryDataAccessObject storage = new InMemoryDataAccessObject();

    // 2. Use case 1: to-do list
    ViewModel<TaskListState> taskViewModel = new ViewModel<>(TaskListState.empty());
    TaskController taskController = new TaskController(
        new ManageTasksInteractor(new TaskPresenter(taskViewModel), storage));
    TaskListView taskView = new TaskListView(taskViewModel, taskController);

    // 3. Use case 2: import calendar
    ViewModel<ImportCalendarState> importViewModel = new ViewModel<>(ImportCalendarState.empty());
    ImportCalendarController importController = new ImportCalendarController(
        new ImportCalendarInteractor(storage, new ImportCalendarPresenter(importViewModel),
            List.of(new IcsCalendarGateway(), new GoogleCalendarGateway())));
    ImportCalendarView importView = new ImportCalendarView(importViewModel, importController);

    // 4. Use case 3: generate the schedule
    ViewModel<SchedulerState> schedulerViewModel = new ViewModel<>(SchedulerState.empty());
    SchedulerController schedulerController = new SchedulerController(
        new SchedulerInteractor(storage, storage, storage, new SchedulerPresenter(schedulerViewModel)));
    SchedulerView schedulerView = new SchedulerView(schedulerViewModel, schedulerController);

    // 5. Use case 4: view and edit the schedule on the week calendar
    ViewModel<CalenderState> calendarViewModel = new ViewModel<>(CalenderState.empty());
    Controller calendarController = new Controller(
        new EditEventsInteractor(new Presenter(calendarViewModel), storage));
    CalenderWeekView calendarView = new CalenderWeekView(calendarViewModel, calendarController);

    // 6. The Schedule tab: a message line at the top, then the generator next to the calendar
    JLabel scheduleMessage = new JLabel();
    scheduleMessage.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 10));
    showHint(scheduleMessage);

    JSplitPane schedulerAndCalendar =
        new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, schedulerView, calendarView);
    schedulerAndCalendar.setResizeWeight(0.0);   // extra width goes to the calendar, not the form

    JPanel scheduleTab = new JPanel(new BorderLayout());
    scheduleTab.add(scheduleMessage, BorderLayout.NORTH);
    scheduleTab.add(schedulerAndCalendar, BorderLayout.CENTER);

    // 7. Keep the tabs in sync. This wiring lives here, in the outermost layer,
    //    so no use case has to know about another one.

    // After a successful Generate: redraw the calendar, and the schedule is up to date again.
    schedulerViewModel.addPropertyChangeListener(evt -> {
      if (schedulerViewModel.getState().getError() == null) {
        calendarController.viewSchedule();
        showHint(scheduleMessage);
      }
    });

    // After tasks change or a calendar is imported, a schedule that was already generated
    // no longer matches. It is only rebuilt when the student clicks Generate, so remind them.
    taskViewModel.addPropertyChangeListener(evt -> {
      if (taskViewModel.getState().getError() == null && storage.getSchedule() != null) {
        showOutOfDate(scheduleMessage);
      }
    });
    importViewModel.addPropertyChangeListener(evt -> {
      if (importViewModel.getState().getErrorMessage() == null && storage.getSchedule() != null) {
        showOutOfDate(scheduleMessage);
      }
    });

    // 8. The three tabs
    JTabbedPane tabs = new JTabbedPane();
    tabs.addTab("To-do list", taskView);
    tabs.addTab("Import calendar", importView);
    tabs.addTab("Schedule", scheduleTab);
    return tabs;
  }

  // The message line at the top of the Schedule tab: the normal hint, or an orange reminder.
  private static void showHint(JLabel label) {
    label.setForeground(Color.DARK_GRAY);
    label.setText(HINT_TEXT);
  }

  private static void showOutOfDate(JLabel label) {
    label.setForeground(new Color(200, 100, 0));
    label.setText(OUT_OF_DATE_TEXT);
  }
}
