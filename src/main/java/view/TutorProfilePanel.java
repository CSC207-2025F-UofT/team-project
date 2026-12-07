package view;

import interface_adapter.leave_review.LeaveReviewController;
import interface_adapter.leave_review.LeaveReviewViewModel;

import javax.swing.*;
import java.util.ArrayList;

public class TutorProfilePanel extends JPanel {
    private final JLabel nameLabel = new JLabel();
    private final JLabel programLabel = new JLabel();
    private final JLabel yearLabel = new JLabel();
    private final JLabel priceLabel = new JLabel();
    private final JLabel ratingLabel = new JLabel();
    private final JLabel coursesLabel = new JLabel();
    private final JTextArea descriptionArea = new JTextArea(10, 10);
    private final JLabel contactLabel = new JLabel();
    private final JTextArea reviewsArea = new JTextArea(10, 10);

    // Embedded review panel
    private final LeaveReviewPanel leaveReviewPanel;

    public TutorProfilePanel(LeaveReviewViewModel leaveReviewViewModel, LeaveReviewController leaveReviewController) {
        setPreferredSize(new java.awt.Dimension(500, 600));
        nameLabel.setAlignmentX(CENTER_ALIGNMENT);
        programLabel.setAlignmentX(CENTER_ALIGNMENT);
        yearLabel.setAlignmentX(CENTER_ALIGNMENT);
        priceLabel.setAlignmentX(CENTER_ALIGNMENT);
        coursesLabel.setAlignmentX(CENTER_ALIGNMENT);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        reviewsArea.setEditable(false);
        reviewsArea.setLineWrap(true);
        reviewsArea.setWrapStyleWord(true);

        // Add tutor info components back in
        add(nameLabel);
        add(programLabel);
        add(yearLabel);
        add(priceLabel);
        add(ratingLabel);
        add(coursesLabel);

        JLabel descriptionLabel = new JLabel("Description: ");
        descriptionLabel.setAlignmentX(LEFT_ALIGNMENT);
        add(descriptionLabel);
        add(new JScrollPane(descriptionArea));

        add(contactLabel);

        // Instantiate and embed the LeaveReviewPanel at the bottom of the profile
        leaveReviewPanel = new LeaveReviewPanel(leaveReviewViewModel, leaveReviewController);
        leaveReviewPanel.setAlignmentX(LEFT_ALIGNMENT);
        add(leaveReviewPanel);
    }

    public void showProfile(String name, ArrayList<String> program, int year, int price, float rating,
                            ArrayList<String> courses, String description, String contact,
                            ArrayList<String> reviews) {
        nameLabel.setText("Name: " + name);
        programLabel.setText("Program: " + String.join(", ", program));
        yearLabel.setText("Year: " + year);
        priceLabel.setText("Charge/Hour: $" + price + " CAD");
        ratingLabel.setText("Rating: ");
        coursesLabel.setText("Courses: " + String.join(", ", courses));
        descriptionArea.setText(description);
        contactLabel.setText("Contact: " + contact);

        if (reviews == null || reviews.isEmpty()) {
            reviewsArea.setText("Reviews: No reviews yet.");
        } else {
            reviewsArea.setText("Reviews:\n- " + String.join("\n- ", reviews));
        }
    }

    // Set the review users once via helper methods
    public void setReviewUsernames(String reviewerUsername, String tutorUsername) {
        leaveReviewPanel.setUsernameReviewer(reviewerUsername);
        leaveReviewPanel.setUsernameTutor(tutorUsername);
    }
}