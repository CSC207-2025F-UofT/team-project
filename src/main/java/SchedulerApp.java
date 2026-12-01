// This class will be replaced by the project's main file.
// Temporary class for use case 3 testing purposes: the generator next to use case 4's calendar

import data_access.InMemoryDataAccessObject;
import data_access.InMemoryScheduleDataAccessObject;
import entity.Event;
import entity.Task;
import interface_adapters.ViewModel;
import interface_adapters.use_case3_scheduler.SchedulerController;
import interface_adapters.use_case3_scheduler.SchedulerPresenter;
import interface_adapters.use_case3_scheduler.SchedulerState;
import interface_adapters.use_case_4_edit_events.CalenderState;
import interface_adapters.use_case_4_edit_events.Controller;
import interface_adapters.use_case_4_edit_events.Presenter;
import use_case.use_case3_scheduler.SchedulerInteractor;
import use_case.use_case4_edit_events.EditEventsInteractor;
import view.CalenderWeekView;
import view.SchedulerView;

import javax.swing.JFrame;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;
import java.time.LocalDate;

public class SchedulerApp {

    public static void main(String[] args) {
        // Swing must be built on its own thread (the Event Dispatch Thread).
        SwingUtilities.invokeLater(() -> {

            // 1. Storage (outermost layer)
            //    tasks + imported events (UC1/UC2), and the one schedule shared by UC3 and UC4
            InMemoryDataAccessObject taskAndEventStorage = new InMemoryDataAccessObject();
            addSampleData(taskAndEventStorage);
            InMemoryScheduleDataAccessObject scheduleStorage = new InMemoryScheduleDataAccessObject();

            // 2. Use case 3: presenter -> interactor -> controller -> view
            ViewModel<SchedulerState> schedulerViewModel = new ViewModel<>(SchedulerState.empty());
            SchedulerPresenter schedulerPresenter = new SchedulerPresenter(schedulerViewModel);
            SchedulerInteractor schedulerInteractor = new SchedulerInteractor(
                    taskAndEventStorage, taskAndEventStorage, scheduleStorage, schedulerPresenter);
            SchedulerController schedulerController = new SchedulerController(schedulerInteractor);
            SchedulerView schedulerView = new SchedulerView(schedulerViewModel, schedulerController);

            // 3. Use case 4: the same wiring as CalenderApp, but reading the shared schedule
            ViewModel<CalenderState> calendarViewModel = new ViewModel<>(CalenderState.empty());
            Presenter calendarPresenter = new Presenter(calendarViewModel);
            EditEventsInteractor calendarInteractor = new EditEventsInteractor(calendarPresenter, scheduleStorage);
            Controller calendarController = new Controller(calendarInteractor);
            CalenderWeekView calendarView = new CalenderWeekView(calendarViewModel, calendarController);

            // 4. Whenever a schedule is generated successfully, redraw the calendar.
            //    Done here so neither use case depends on the other.
            schedulerViewModel.addPropertyChangeListener(evt -> {
                if (schedulerViewModel.getState().getError() == null) {
                    calendarController.viewSchedule();
                }
            });

            // 5. Generator on the left, calendar on the right
            JFrame frame = new JFrame("Generate schedule");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);   // closing the window ends the program
            frame.add(new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, schedulerView, calendarView));
            frame.pack();
            frame.setLocationRelativeTo(null);   // centre on the screen
            frame.setVisible(true);
        });
    }

    // A few tasks and classes so there is something to schedule around
    private static void addSampleData(InMemoryDataAccessObject storage) {
        LocalDate today = LocalDate.now();

        storage.saveTask(new Task("t1", "CSC207 project UI", 180, "Scheduler view", "NO"));
        storage.saveTask(new Task("t2", "CSC258 milestone", 120, "Next milestone", "NO"));
        storage.saveTask(new Task("t3", "Read chapter 5", 60, "", "NO"));

        storage.saveEvent(new Event("e1", "CSC207 Lecture", "",
                today.atTime(10, 0), today.atTime(11, 30)));
        storage.saveEvent(new Event("e2", "CSC258 Lab", "",
                today.plusDays(1).atTime(13, 0), today.plusDays(1).atTime(15, 0)));
    }
}