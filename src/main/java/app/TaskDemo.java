package app;
import use_case.task.TaskService;
import view.TaskPanel;

import javax.swing.*;

public class TaskDemo {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Lo-Fi Companion - Tasks");

            TaskService taskService = new TaskService();

            frame.setContentPane(new TaskPanel(taskService));

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(550, 400);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
