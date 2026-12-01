package view;

import interface_adapter.logged_in.TutorLoggedInController;
import interface_adapter.logged_in.TutorLoggedInState;
import interface_adapter.logged_in.TutorLoggedInViewModel;
import interface_adapter.logged_in.TutorLoggedInViewModelListener;

import javax.swing.*;
import java.awt.*;

public class TutorLoggedInView extends JPanel implements TutorLoggedInViewModelListener {
    private final TutorLoggedInViewModel tutorLoggedInViewModel;
    private TutorLoggedInController tutorLoggedInController;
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

        JButton view = new JButton("View Profile");
        view.setSize(30, 20);
        view.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        panel.add(view);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        JButton edit = new JButton("Edit Profile");
        edit.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        edit.setSize(30, 20);
        panel.add(edit);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        JButton logout = new JButton("Log Out");
        logout.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        logout.setSize(30, 20);
        panel.add(logout);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        view.addActionListener(e -> {
            final TutorLoggedInState s = tutorLoggedInViewModel.getState();
            final TutorProfilePanel panel1 = new TutorProfilePanel();
            panel1.showProfile(s.getName(), s.getProgram(), s.getYear(), (int) s.getRate(),
                    s.getCourses(), s.getDescription(), s.getContact());
            JOptionPane.showMessageDialog(this, panel1, "Profile", JOptionPane.PLAIN_MESSAGE);
        });

        panel.add(Box.createVerticalGlue());

        setLayout(new BorderLayout());
        add(panel, BorderLayout.CENTER);
    }

    public String getViewName() {
        return TutorLoggedInViewModel.VIEW_NAME;
    }

    public void setTutorLoggedInController(TutorLoggedInController controller) {
        this.tutorLoggedInController = controller;
    }

    @Override
    public void stateChanged() {
        String username = tutorLoggedInViewModel.getState().getName();
        welcome.setText("Welcome, " + (username.isEmpty() ? "Tutor" : username) + "!");
    }
}