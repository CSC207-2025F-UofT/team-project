package view;

import app.TutorProfileViewFactory;
import data_access.InMemoryReviewDataAccessObject;
import entities.Tutor;
import entities.User;
import interface_adapter.logged_in.*;
import interface_adapter.logout.LogoutController;
import use_case.leave_review.LeaveReviewDataAccessInterface;

import javax.swing.*;
import java.awt.*;

public class TutorLoggedInView extends JPanel implements TutorLoggedInViewModelListener {
    LeaveReviewDataAccessInterface dataAccessObject = new LeaveReviewDataAccessInterface() {
        @Override
        public User getUser(String usernameUser) {
            return dataAccessObject.getUser(usernameUser);
        }

        @Override
        public Tutor getTutor(String usernameTutor) {
            return dataAccessObject.getTutor(usernameTutor);
        }

        @Override
        public boolean existsReview(String usernameUser, String usernameTutor) {
            return dataAccessObject.existsReview(usernameUser, usernameTutor);
        }

        @Override
        public void saveTutor(Tutor tutor) {
            dataAccessObject.saveTutor(tutor);
        }
    };
    private final TutorLoggedInViewModel tutorLoggedInViewModel;
    private LoggedInController loggedInController;
    private LogoutController logoutController;
    private final JLabel welcome = new JLabel("Welcome, Tutor!");

    public TutorLoggedInView(TutorLoggedInViewModel tutorLoggedInViewModel) {
        this.tutorLoggedInViewModel = tutorLoggedInViewModel;
        this.tutorLoggedInViewModel.addListener(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(Box.createRigidArea(new Dimension(0, 30)));

        welcome.setFont(new Font("Times", Font.ITALIC, 40));
        welcome.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        panel.add(welcome);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        JButton search = new JButton("Browse Tutors");
        search.setSize(30, 20);
        search.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        panel.add(search);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));


        JButton saved = new JButton("Saved Tutors");
        saved.setSize(30, 20);
        saved.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        panel.add(saved);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        JButton view = new JButton("View Profile");
        view.setSize(30, 20);
        view.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        panel.add(view);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        JButton edit = new JButton("Edit Profile");
        edit.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        edit.setSize(30, 20);
        edit.addActionListener(e -> loggedInController.switchToEditProfileView());
        panel.add(edit);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        JButton logout = new JButton("Log Out");
        logout.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        logout.setSize(30, 20);
        logout.addActionListener(e -> logoutController.execute());
        panel.add(logout);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        view.addActionListener(e -> {
            final TutorLoggedInState s = tutorLoggedInViewModel.getState();

            InMemoryReviewDataAccessObject reviewDataAccessObject = new InMemoryReviewDataAccessObject();

            // Create the panel using your factory
            final TutorProfilePanel panel1 = TutorProfileViewFactory.create(reviewDataAccessObject);

            // Call showProfile with only profile data
            panel1.showProfile(
                    s.getName(),
                    s.getProgram(),
                    s.getYear(),
                    (int) s.getRate(),
                    s.getRating(),
                    s.getCourses(),
                    s.getDescription(),
                    s.getContact(),
                    s.getReviews()
            );

            JOptionPane.showMessageDialog(this, panel1, "Profile", JOptionPane.PLAIN_MESSAGE);
        });

        panel.add(Box.createVerticalGlue());

        setLayout(new BorderLayout());
        add(panel, BorderLayout.CENTER);
    }

    public String getViewName() {
        return TutorLoggedInViewModel.VIEW_NAME;
    }

    public void setLoggedInController(LoggedInController controller) {
        this.loggedInController = controller;
    }

    @Override
    public void stateChanged() {
        String username = tutorLoggedInViewModel.getState().getName();
        welcome.setText("Welcome, " + (username.isEmpty() ? "Tutor" : username) + "!");
    }

    public void setLogoutController(LogoutController logoutController) { this.logoutController = logoutController;
    }
}