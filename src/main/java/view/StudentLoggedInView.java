package view;

import data_access.InMemoryReviewDataAccessObject;
import interface_adapter.logged_in.LoggedInController;
import interface_adapter.logged_in.StudentLoggedInViewModel;
import interface_adapter.logged_in.StudentLoggedInViewModelListener;
import interface_adapter.logout.LogoutController;
import use_case.leave_review.LeaveReviewDataAccessInterface;

import javax.swing.*;
import java.awt.*;

public class StudentLoggedInView extends JPanel implements StudentLoggedInViewModelListener {
    private final StudentLoggedInViewModel studentLoggedInViewModel;
    private LoggedInController loggedInController;
    private LogoutController logoutController;
    private final JLabel welcome = new JLabel("Welcome, Student!");

    public StudentLoggedInView(StudentLoggedInViewModel studentLoggedInViewModel, LeaveReviewDataAccessInterface dataAccessObject) {
        this.studentLoggedInViewModel = studentLoggedInViewModel;
        // Keep a clean reference to the data access interface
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
        search.addActionListener(e -> {
            final var currentState = studentLoggedInViewModel.getState();
            // Cast safely to InMemoryReviewDataAccessObject since BrowseTutorsPanel expects it
            InMemoryReviewDataAccessObject reviewDAO = (InMemoryReviewDataAccessObject) dataAccessObject;
            BrowseTutorsPanel browsePanel = new BrowseTutorsPanel(reviewDAO, currentState.getUsername());
            browsePanel.loadTutors();
            JOptionPane.showMessageDialog(this, browsePanel, "Browse Tutors", JOptionPane.PLAIN_MESSAGE);
        });

        JButton status = new JButton("Become a Tutor");
        status.setSize(30, 20);
        status.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        status.addActionListener(e -> loggedInController.switchToProfileCreationView());
        panel.add(status);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        JButton logout = new JButton("Log Out");
        logout.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        logout.setSize(30, 20);
        logout.addActionListener(e -> logoutController.execute());
        panel.add(logout);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        panel.add(Box.createVerticalGlue());

        setLayout(new BorderLayout());
        add(panel, BorderLayout.CENTER);
    }

    public String getViewName() {
        return StudentLoggedInViewModel.VIEW_NAME;
    }

    public void setLoggedInController(LoggedInController controller) {
        this.loggedInController = controller;
    }

    public void setLogoutController(LogoutController controller) {
        this.logoutController = controller;
    }

    @Override
    public void stateChanged() {
        String username = studentLoggedInViewModel.getState().getUsername();
        welcome.setText("Welcome, " + username + "!");
    }
}