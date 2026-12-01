package view;

import interface_adapter.logged_in.StudentLoggedInController;
import interface_adapter.logged_in.StudentLoggedInViewModel;
import interface_adapter.logged_in.StudentLoggedInViewModelListener;

import javax.swing.*;
import java.awt.*;

public class StudentLoggedInView extends JPanel implements StudentLoggedInViewModelListener {
    private final StudentLoggedInViewModel studentLoggedInViewModel;
    private StudentLoggedInController studentLoggedInController;
    private final JLabel welcome = new JLabel("Welcome, Student!");

    public StudentLoggedInView(StudentLoggedInViewModel studentLoggedInViewModel) {
        this.studentLoggedInViewModel = studentLoggedInViewModel;
        this.studentLoggedInViewModel.addListener(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(Box.createRigidArea(new Dimension(0, 30)));

        welcome.setFont(new Font("Times", Font.ITALIC, 40));
        welcome.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        panel.add(welcome);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        JButton save = new JButton("Saved Tutors");
        save.setSize(30, 20);
        save.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        panel.add(save);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        JButton search = new JButton("Browse Tutors");
        search.setSize(30, 20);
        search.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        panel.add(search);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        JButton status = new JButton("Become a Tutor");
        status.setSize(30, 20);
        status.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        status.addActionListener(e -> studentLoggedInController.switchToProfileCreationView());
        panel.add(status);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        JButton logout = new JButton("Log Out");
        logout.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        logout.setSize(30, 20);
        panel.add(logout);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        // TODO: listeners for Saved Tutors, Browse Tutors and Log Out
        // come when those use cases exist.

        panel.add(Box.createVerticalGlue());

        setLayout(new BorderLayout());
        add(panel, BorderLayout.CENTER);
    }

    public String getViewName() {
        return StudentLoggedInViewModel.VIEW_NAME;
    }

    public void setStudentLoggedInController(StudentLoggedInController controller) {
        this.studentLoggedInController = controller;
    }

    @Override
    public void stateChanged() {
        String username = studentLoggedInViewModel.getState().getUsername();
        welcome.setText("Welcome, " + (username.isEmpty() ? "Student" : username) + "!");
    }
}