package view;

import interface_adapter.profile_creation.ProfileCreationController;
import interface_adapter.profile_creation.ProfileCreationState;
import interface_adapter.profile_creation.ProfileCreationViewModel;
import interface_adapter.profile_creation.ProfileCreationViewModelListener;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;

public class MakeProfileView extends JPanel implements ProfileCreationViewModelListener {
    private final ProfileCreationViewModel profileCreationViewModel;
    private ProfileCreationController profileCreationController;
    private final JLabel errorLabel = new JLabel(" ");

    private final JLabel title = new JLabel("Profile Information");
    private final JTextField nameField = new JTextField(10);
    private final JTextField yearField = new JTextField(3);
    private final JTextField priceField = new JTextField(3);
    JTextField courseField = new JTextField(6);
    private final JTextArea description = new JTextArea(9, 6);
    private final JTextField contactField = new JTextField(30);
    private final ItemList programList = new ItemList();
    private final ItemList courseList = new ItemList();
    private final Deque<ItemList.Memento> programHistory = new ArrayDeque<>();
    private final Deque<ItemList.Memento> courseHistory = new ArrayDeque<>();
    private final JLabel pro = new JLabel(" ");
    private final JLabel crs = new JLabel(" ");
    private final JButton undoProgramsButton = new JButton("UNDO");
    private final JButton undoCoursesButton = new JButton("UNDO");

    public MakeProfileView(ProfileCreationViewModel profileCreationViewModel) {
        this.profileCreationViewModel = profileCreationViewModel;
        this.profileCreationViewModel.addListener(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        // aesthetic space above
        JLabel title = new JLabel("Profile Information");
        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        JLabel name = new JLabel("Name: ");
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(name);
        panel.add(Box.createRigidArea(new Dimension(0, 3)));

        nameField.setMaximumSize(nameField.getPreferredSize());
        nameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(nameField);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));

        JLabel occup = new JLabel("Add Programs:");
        occup.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(occup);

        JPanel programs = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        programs.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField enterPro = new JTextField(10);
        JButton adderButton = new JButton("+ADD");
        JButton clearProgramsButton = new JButton("CLEAR");
        undoProgramsButton.setEnabled(false);

        adderButton.addActionListener(e -> {
            String program = enterPro.getText().trim();
            if (!program.isEmpty() && programList.size() < 3) {
                programHistory.push(programList.createMemento());   // snapshot first
                programList.add(program);
                enterPro.setText("");
                showLists();
            }
        });

        clearProgramsButton.addActionListener(e -> {
            if (!programList.isEmpty()) {                            // no snapshot for a no-op
                programHistory.push(programList.createMemento());
                programList.clear();
                showLists();
            }
        });

        undoProgramsButton.addActionListener(e -> {
            if (!programHistory.isEmpty()) {
                programList.restore(programHistory.pop());
                showLists();
            }
        });

        programs.add(enterPro);
        programs.add(adderButton);
        programs.add(clearProgramsButton);
        programs.add(undoProgramsButton);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        programs.setMaximumSize(new Dimension(Integer.MAX_VALUE, programs.getPreferredSize().height));
        // bug fix: keep the FlowLayout from expanding
        panel.add(programs);
        panel.add(pro);
        pro.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel year = new JLabel("Year:");
        year.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(year);
        panel.add(Box.createRigidArea(new Dimension(0, 3)));

        JTextField yearField = new JTextField(3);
        yearField.setMaximumSize(yearField.getPreferredSize());
        yearField.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(yearField);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));

        JLabel price = new JLabel("Charge/Hour (CAD): ");
        price.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(price);
        panel.add(Box.createRigidArea(new Dimension(0, 3)));

        JTextField priceField = new JTextField(3);
        priceField.setMaximumSize(priceField.getPreferredSize());
        priceField.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(priceField);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));

        JLabel courses = new JLabel("Add Courses:");
        courses.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(courses);
        panel.add(Box.createRigidArea(new Dimension(0, 3)));

        JPanel coursediff = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        coursediff.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField courseField = new JTextField(6);
        JButton addButton = new JButton("+ADD");
        JButton clearCoursesButton = new JButton("CLEAR");
        undoCoursesButton.setEnabled(false);

        addButton.addActionListener(e -> {
            String course = courseField.getText().trim();
            if (!course.isEmpty()) {
                courseHistory.push(courseList.createMemento());   // snapshot first
                courseList.add(course);
                courseField.setText("");
                showLists();
            }
        });

        clearCoursesButton.addActionListener(e -> {
            if (!courseList.isEmpty()) {
                courseHistory.push(courseList.createMemento());
                courseList.clear();
                showLists();
            }
        });

        undoCoursesButton.addActionListener(e -> {
            if (!courseHistory.isEmpty()) {
                courseList.restore(courseHistory.pop());
                showLists();
            }
        });

        coursediff.add(courseField);
        coursediff.add(addButton);
        coursediff.add(clearCoursesButton);
        coursediff.add(undoCoursesButton);
        coursediff.setMaximumSize(new Dimension(Integer.MAX_VALUE, coursediff.getPreferredSize().height));
        panel.add(coursediff);
        panel.add(crs);
        coursediff.setMaximumSize(new Dimension(Integer.MAX_VALUE, coursediff.getPreferredSize().height));
        panel.add(Box.createRigidArea(new Dimension(0, 3)));

        JLabel describe = new JLabel("Description:");
        describe.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(describe);
        JTextArea description = new JTextArea(9, 6);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        // Wrap it inside a JScrollPane for scroll function! :)
        JScrollPane scrollPane = new JScrollPane(description);
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        Dimension boxSize = new Dimension(Integer.MAX_VALUE, 100);
        scrollPane.setPreferredSize(boxSize);
        scrollPane.setMaximumSize(boxSize);
        panel.add(scrollPane);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));

        JLabel contact = new JLabel("Your Contact: ");
        contact.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(contact);
        panel.add(Box.createRigidArea(new Dimension(0, 3)));

        contactField.setMaximumSize(contactField.getPreferredSize());
        contactField.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(contactField);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        // error message from the presenter
        errorLabel.setForeground(Color.RED);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(errorLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        JButton save = new JButton("SAVE");
        panel.add(save);
        JButton back = new JButton("BACK");

        back.addActionListener(
                new ActionListener() {
                    public void actionPerformed(ActionEvent evt) {
                        if (profileCreationViewModel.getState().isEditing()) {
                            profileCreationController.switchToTutorLoggedInView();
                        } else {
                            profileCreationController.switchToStudentLoggedInView();
                        }
                    }
                });
        panel.add(back);

        // hand the data entered to the controller
        save.addActionListener(e -> profileCreationController.execute(
                nameField.getText().trim(),
                priceField.getText(),
                programList,
                yearField.getText(),
                courseList,
                description.getText().trim(),
                contactField.getText().trim()));

        panel.add(Box.createVerticalGlue());

        setLayout(new BorderLayout());
        add(panel, BorderLayout.CENTER);
    }

    private void showLists() {
        pro.setText(programList.isEmpty() ? " " : String.join("  ", programList));
        crs.setText(courseList.isEmpty() ? " " : String.join("  ", courseList));
        undoProgramsButton.setEnabled(!programHistory.isEmpty());
        undoCoursesButton.setEnabled(!courseHistory.isEmpty());
    }

    public String getViewName() {
        return ProfileCreationViewModel.VIEW_NAME;
    }

    public void setProfileCreationController(ProfileCreationController controller) {
        this.profileCreationController = controller;
    }

    @Override
    public void stateChanged() {
        final ProfileCreationState s = profileCreationViewModel.getState();

        if (s.isPrefill()) {
            nameField.setText(s.getName());
            yearField.setText(s.getYear());
            priceField.setText(String.valueOf(s.getRate()));
            description.setText(s.getDescription());
            contactField.setText(s.getContact());

            final ArrayList<String> programs = new ArrayList<String>(s.getProgram());
            programList.clear();
            programList.addAll(programs);
            final ArrayList<String> courses = new ArrayList<String>(s.getCourses());
            courseList.clear();
            courseList.addAll(courses);
            showLists();

            title.setText(s.isEditing() ? "Edit Profile" : "Profile Information");

            undoProgramsButton.setEnabled(false);
            undoCoursesButton.setEnabled(false);

            s.setPrefill(false);
        }

        errorLabel.setText(s.getError().isEmpty() ? " " : s.getError());
    }
    }