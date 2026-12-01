// This class will be replaced by the project's main file.
// Temporary class for use case 4 testing purposes: just the week calendar

import data_access.InMemoryScheduleDataAccessObject;
import interface_adapters.ViewModel;
import interface_adapters.use_case_4_edit_events.CalenderState;
import interface_adapters.use_case_4_edit_events.Controller;
import interface_adapters.use_case_4_edit_events.Presenter;
import use_case.use_case4_edit_events.EditEventsInteractor;
import use_case.use_case4_edit_events.EventDataAccessInterface;
import view.CalenderWeekView;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;

public class CalenderApp {

    public static void main(String[] args) {
        // Swing must be built on its own thread (the Event Dispatch Thread).
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Calendar");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);   // closing the window ends the program
            frame.add(createContent());
            frame.pack();
            frame.setLocationRelativeTo(null);   // centre on the screen
            frame.setVisible(true);
        });
    }

    // Wires the layers together, the same order as TaskListApp
    static JComponent createContent() {
        // 1. Storage (outermost layer), reusing the sample week from EventEditorApp
        EventDataAccessInterface storage = new InMemoryScheduleDataAccessObject(EventEditorApp.sampleSchedule());

        // 2. View model: holds the screen's state, starting empty
        ViewModel<CalenderState> viewModel = new ViewModel<>(CalenderState.empty());

        // 3. Presenter -> interactor -> controller, inside out
        Presenter presenter = new Presenter(viewModel);
        EditEventsInteractor interactor = new EditEventsInteractor(presenter, storage);
        Controller controller = new Controller(interactor);

        // 4. The view listens to the view model and sends clicks to the controller
        CalenderWeekView weekView = new CalenderWeekView(viewModel, controller);

        // 5. A hint about the colours and clicking
        JLabel hint = new JLabel("<html>Click a block to open it in the event editor. "
                + "<font color='#4285F4'>Blue</font> = event, <font color='#34A853'>green</font> = focus block.</html>");
        hint.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 0, 10));

        JPanel content = new JPanel(new BorderLayout());
        content.add(hint, BorderLayout.NORTH);
        content.add(weekView, BorderLayout.CENTER);

        // 6. Draw the week as soon as the window opens
        controller.viewSchedule();
        return content;
    }
}
