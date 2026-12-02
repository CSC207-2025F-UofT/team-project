package app;

import data_access.TaskFileStore;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Path;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import use_case.task.TaskService;

/** Runs the task use case with a separate demo save, not the shared room's file. */
public final class TaskDemo {
    private TaskDemo() {
    }

    public static void main(String[] args) {
        Path file = Path.of(System.getProperty("user.home"), ".lofi-companion", "tasks-demo.json");
        try {
            TaskService service = new TaskService(new TaskFileStore(file));
            SwingUtilities.invokeLater(() -> show(service));
        } catch (IOException failure) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null, failure.getMessage(),
                    "Could not open task storage", JOptionPane.ERROR_MESSAGE));
        }
    }

    private static void show(TaskService service) {
        TaskAssembly tasks = new TaskAssembly(service);
        JFrame frame = new JFrame("Lo-Fi Companion - Tasks");
        frame.setContentPane(tasks.panel());
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                tasks.close();
            }
        });
        frame.setSize(550, 400);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        tasks.panel().load();
    }
}
