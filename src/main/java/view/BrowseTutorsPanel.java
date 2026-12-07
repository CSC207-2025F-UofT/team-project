package view;

import entities.Tutor;
import app.TutorProfileViewFactory;
import data_access.InMemoryReviewDataAccessObject;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BrowseTutorsPanel extends JPanel {
    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> tutorListUI = new JList<>(listModel);
    private final JButton viewProfileButton = new JButton("View Selected Tutor Profile");

    private final InMemoryReviewDataAccessObject dataAccess;
    private final String currentUsername;

    public BrowseTutorsPanel(InMemoryReviewDataAccessObject dataAccess, String currentUsername) {
        this.dataAccess = dataAccess;
        this.currentUsername = currentUsername;

        // Ensure default demo tutors exist if the DAO is empty
        initializeDefaultTutors();

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(500, 400));

        // Title Header
        JLabel titleLabel = new JLabel("Browse Available Tutors", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Populate list items visually
        loadTutors();

        tutorListUI.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tutorListUI.setFont(new Font("Arial", Font.PLAIN, 14));
        add(new JScrollPane(tutorListUI), BorderLayout.CENTER);

        // Bottom Button Panel
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 15, 0));
        viewProfileButton.setFont(new Font("Arial", Font.BOLD, 14));
        bottomPanel.add(viewProfileButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // Action Listener to open the profile panel via button
        viewProfileButton.addActionListener(e -> handleViewProfile());

        // Allow double-clicking directly on a tutor item to open their profile
        tutorListUI.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    handleViewProfile();
                }
            }
        });
    }

    private void handleViewProfile() {
        String selectedValue = tutorListUI.getSelectedValue();
        if (selectedValue != null) {
            String tutorUsername = extractUsername(selectedValue);
            openTutorProfile(tutorUsername);
        } else {
            JOptionPane.showMessageDialog(this, "Please select a tutor from the list first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void initializeDefaultTutors() {
        if (dataAccess.getTutors() == null || dataAccess.getTutors().isEmpty()) {
            try {
                // Tutor 1: John Doe
                Tutor tutor1 = new Tutor("john_math", "password");
                tutor1.setName("Chris P. Bacon");
                tutor1.setPrograms(new ArrayList<>(Arrays.asList("Computer Science", "Mathematics")));
                tutor1.setYear(3);
                tutor1.setRate(35);
                tutor1.setCourses(new ArrayList<>(Arrays.asList("CSC108", "MAT137")));
                tutor1.setDescription("Patient upper-year math and programming tutor specializing in algorithms and discrete math.");
                tutor1.setContact("baconator@mail.utoronto.ca");
                dataAccess.saveTutor(tutor1);

                // Tutor 2: Sarah Jenkins
                Tutor tutor2 = new Tutor("sarah_chem", "password");
                tutor2.setName("Alex Lubczenko");
                tutor2.setPrograms(new ArrayList<>(Arrays.asList("Bioinformatics Specialist", "Ecology Minor")));
                tutor2.setYear(2);
                tutor2.setRate(40);
                tutor2.setCourses(new ArrayList<>(Arrays.asList("CHM135", "BIO120")));
                tutor2.setDescription("I suffered through lifesci so you dont have to!");
                tutor2.setContact("example@mail.utoronto.ca");
                dataAccess.saveTutor(tutor2);

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    private String extractUsername(String displayString) {
        int start = displayString.indexOf("Username: ") + 10;
        int end = displayString.lastIndexOf(")");
        return displayString.substring(start, end);
    }

    private void openTutorProfile(String tutorUsername) {
        Tutor tutor = dataAccess.getTutor(tutorUsername);
        if (tutor != null) {
            TutorProfilePanel profilePanel = TutorProfileViewFactory.create(dataAccess);
            profilePanel.setReviewUsernames(currentUsername, tutor.getUsername());

            ArrayList<String> reviewStrings = new ArrayList<>();
            if (tutor.getReviews() != null) {
                tutor.getReviews().forEach(r -> reviewStrings.add(r.getReviewer().getUsername() + " (" + r.getRating() + "/5): " + r.getContents()));
            }

            // Safe fallback and null checks for all fields
            String name = tutor.getTutorName() != null ? tutor.getTutorName() : tutor.getUsername();
            List<String> rawPrograms = tutor.getPrograms();
            ArrayList<String> programsList = rawPrograms != null ? new ArrayList<>(rawPrograms) : new ArrayList<>();

            List<String> rawCourses = tutor.getCourses();
            ArrayList<String> coursesList = rawCourses != null ? new ArrayList<>(rawCourses) : new ArrayList<>();

            profilePanel.showProfile(
                    name,
                    programsList,
                    tutor.getYear(),
                    (int) tutor.getRate(),
                    tutor.getRating(),
                    coursesList,
                    tutor.getDescription() != null ? tutor.getDescription() : "",
                    tutor.getContact() != null ? tutor.getContact() : "",
                    reviewStrings
            );

            JScrollPane scrollPane = new JScrollPane(profilePanel);
            scrollPane.setPreferredSize(new Dimension(500, 600));
            JOptionPane.showMessageDialog(this, scrollPane, "Tutor Profile: " + name, JOptionPane.PLAIN_MESSAGE);
        }
    }

    public void loadTutors() {
        listModel.clear();
        if (dataAccess != null && dataAccess.getTutors() != null) {
            for (Tutor tutor : dataAccess.getTutors().values()) {
                String name = tutor.getTutorName() != null ? tutor.getTutorName() : tutor.getUsername();
                List<String> progs = tutor.getPrograms();
                String progStr = (progs != null && !progs.isEmpty()) ? String.join(", ", progs) : "General";
                String displayName = name + " — " + progStr + " (Username: " + tutor.getUsername() + ")";
                listModel.addElement(displayName);
            }
        }
    }
}