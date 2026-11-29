// This class will be replaced by the project's main file.
// Temporary class for use case 4 testing purposes

import entity.Event;
import entity.FocusBlock;
import entity.Schedule;
import interface_adapters.ViewModel;
import interface_adapters.use_case_4_edit_events.CalenderState;
import interface_adapters.use_case_4_edit_events.Controller;
import interface_adapters.use_case_4_edit_events.Presenter;
import use_case.use_case4_edit_events.EditEventsInteractor;
import use_case.use_case4_edit_events.EventDataAccessInterface;
import view.CalenderView;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class CalenderApp {

    // Temporary storage that holds one Schedule, only for testing use case 4
    private static class SingleScheduleStorage implements EventDataAccessInterface {
        private Schedule schedule;

        SingleScheduleStorage(Schedule schedule) {
            this.schedule = schedule;
        }

        @Override
        public Schedule getSchedule() {
            return schedule;
        }

        @Override
        public void saveSchedule(Schedule schedule) {
            this.schedule = schedule;
        }
    }

    public static void main(String[] args) {
        // Swing must be built on its own thread (the Event Dispatch Thread).
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Edit events");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);   // closing the window ends the program
            frame.add(createContent());
            frame.pack();
            frame.setLocationRelativeTo(null);   // centre on the screen
            frame.setVisible(true);
        });
    }

    // Wires the layers together, the same order as TaskListApp
    static JComponent createContent() {
        // 1. Storage (outermost layer), with a few events to edit
        EventDataAccessInterface storage = new SingleScheduleStorage(sampleSchedule());

        // 2. View model: holds the screen's state, starting empty
        ViewModel<CalenderState> viewModel = new ViewModel<>(CalenderState.empty());

        // 3. Presenter -> interactor -> controller, inside out
        Presenter presenter = new Presenter(viewModel);
        EditEventsInteractor interactor = new EditEventsInteractor(presenter, storage);
        Controller controller = new Controller(interactor);

        // 4. The view listens to the view model and sends clicks to the controller
        CalenderView view = new CalenderView(viewModel, controller);

        // 5. A hint listing the event ids, since the view looks events up by id
        JLabel hint = new JLabel("<html>Try these event IDs: <b>e1</b> Lecture (Mon), <b>e2</b> Lab (Wed), "
                + "<b>e3</b> Tutorial (Fri), <b>f1</b> Study focus block (Tue)</html>");
        hint.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 0, 10));

        JPanel content = new JPanel(new BorderLayout());
        content.add(hint, BorderLayout.NORTH);
        content.add(view, BorderLayout.CENTER);
        return content;
    }

    // A week starting this Monday, with three fixed events and one focus block
    static Schedule sampleSchedule() {
        LocalDate monday = LocalDate.now().with(java.time.DayOfWeek.MONDAY);
        Schedule schedule = new Schedule("week", monday.atStartOfDay(), monday.plusDays(7).atStartOfDay());
        schedule.addTimeBlock(new Event("e1", "Lecture", "CSC207", at(monday, 0, 10, 0), at(monday, 0, 11, 0)));
        schedule.addTimeBlock(new FocusBlock("f1", "task1", "Study", "Review notes", at(monday, 1, 13, 0), at(monday, 1, 14, 30)));
        schedule.addTimeBlock(new Event("e2", "Lab", "", at(monday, 2, 10, 0), at(monday, 2, 12, 0)));
        schedule.addTimeBlock(new Event("e3", "Tutorial", "", at(monday, 4, 14, 0), at(monday, 4, 15, 0)));
        return schedule;
    }

    private static LocalDateTime at(LocalDate monday, int daysAfter, int hour, int minute) {
        return LocalDateTime.of(monday.plusDays(daysAfter), LocalTime.of(hour, minute));
    }
}
