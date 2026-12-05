package app;

import interface_adapter.task.TaskController;
import interface_adapter.task.TaskPresenter;
import interface_adapter.task.TaskViewModel;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.swing.SwingUtilities;
import use_case.task.TaskInteractor;
import use_case.task.TaskService;
import view.TaskPanel;

/** Wires the same task panel into the main window and the standalone demo. */
final class TaskAssembly implements AutoCloseable {
    private final ExecutorService worker = Executors.newSingleThreadExecutor(
            action -> new Thread(action, "lofi-tasks"));
    private final TaskPanel panel;

    TaskAssembly(TaskService service) {
        TaskViewModel model = new TaskViewModel();
        TaskPresenter presenter = new TaskPresenter(model, SwingUtilities::invokeLater);
        TaskController controller = new TaskController(new TaskInteractor(service, presenter), worker);
        panel = new TaskPanel(controller, model);
    }

    TaskPanel panel() {
        return panel;
    }

    @Override
    public void close() {
        panel.close();
        worker.shutdown();
    }
}
