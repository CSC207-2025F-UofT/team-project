package view;

import interface_adapter.leave_review.LeaveReviewController;
import interface_adapter.leave_review.LeaveReviewState;
import interface_adapter.leave_review.LeaveReviewViewModel;
import interface_adapter.leave_review.LeaveReviewViewModelListener;

import javax.swing.*;

/**
 * Panel on a tutor's profile that shows the tutor's average rating and
 * lets the user leave a review. Clicking "+ Add review" opens a form
 * (rating 1 to 5 and comments); the button stays hidden after a review
 * is saved.
 */
public class LeaveReviewPanel extends JPanel implements LeaveReviewViewModelListener {
    private final LeaveReviewViewModel viewModel;
    private final LeaveReviewController controller;
    private String usernameReviewer;
    private String usernameTutor;
    private final JLabel averageLabel = new JLabel("No ratings");
    private final JButton addReviewButton = new JButton("+ Add review");
    private final JPanel formPanel = new JPanel();
    private final JComboBox<Integer> ratingBox = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
    private final JTextArea commentsArea = new JTextArea(4, 20);
    private final JButton saveButton = new JButton("Save");
    private final JLabel errorLabel = new JLabel();
    
    /**
     * Creates the panel and registers it as a listener of the view model.
     *
     * @param viewModel the view model holding the average rating and errors
     * @param controller the controller called when the user saves their review
     */
    public LeaveReviewPanel(LeaveReviewViewModel viewModel,
                            LeaveReviewController controller) {
        this.viewModel = viewModel;
        this.controller = controller;
        viewModel.addListener(this);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        formPanel.add(new JLabel("Rating:"));
        formPanel.add(ratingBox);
        formPanel.add(new JLabel("Comments: "));
        formPanel.add(commentsArea);
        commentsArea.setLineWrap(true);
        commentsArea.setWrapStyleWord(true);
        formPanel.add(saveButton);
        formPanel.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE,
                formPanel.getPreferredSize().height));
        add(averageLabel);
        add(addReviewButton);
        add(formPanel);
        add(errorLabel);
        setAlignmentX(LEFT_ALIGNMENT);
        averageLabel.setAlignmentX(LEFT_ALIGNMENT);
        addReviewButton.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.setAlignmentX(LEFT_ALIGNMENT);
        errorLabel.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.setVisible(false);
        
        addReviewButton.addActionListener(e -> {
            addReviewButton.setVisible(false);
            formPanel.setVisible(true);
        });
        
        saveButton.addActionListener(e -> {
            this.controller.execute(usernameReviewer, usernameTutor,
                    (Integer) ratingBox.getSelectedItem(),
                    commentsArea.getText());
        });
    }
    
    /**
     * Sets the username of the logged-in user who wrote the review.
     *
     * @param usernameReviewer the reviewer's username
     */
    public void setUsernameReviewer(String usernameReviewer) {
        this.usernameReviewer = usernameReviewer;
    }
    
    /**
     * Sets the username of the tutor whose profile is displayed.
     *
     * @param usernameTutor the tutor's username
     */
    public void setUsernameTutor(String usernameTutor) {
        this.usernameTutor = usernameTutor;
    }
    
    /**
     * Shows the error message if the review was not saved, otherwise
     * updates the average rating and closes the form.
     */
    @Override
    public void stateChanged() {
        final LeaveReviewState state = viewModel.getState();
        if (state.getErrorMessage() != null) {
            errorLabel.setText(state.getErrorMessage());
            formPanel.setVisible(true);
        }
        
        else {
            errorLabel.setText("");
            averageLabel.setText("Average: " + state.getAverageRating());
            formPanel.setVisible(false);
        }
    }
}
