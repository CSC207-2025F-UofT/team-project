package view;

import interface_adapter.edit_review.EditReviewController;
import interface_adapter.edit_review.EditReviewState;
import interface_adapter.edit_review.EditReviewViewModel;
import interface_adapter.edit_review.EditReviewViewModelListener;
import javax.swing.*;

/**
 * Panel that shows the user's own review of a tutor and lets them edit it.
 * Hidden until the user has left a review. Clicking "Edit review" opens a
 * form prefilled with the current rating and comments.
 */
public class EditReviewPanel extends JPanel implements EditReviewViewModelListener {
    private final EditReviewViewModel viewModel;
    private final EditReviewController controller;
    private String usernameReviewer;
    private String usernameTutor;
    private final JLabel reviewLabel = new JLabel();
    private final JButton editButton = new JButton("Edit review");
    private final JPanel formPanel = new JPanel();
    private final JComboBox<Integer> ratingBox = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
    private final JTextArea commentsArea = new JTextArea(4, 20);
    private final JButton saveButton = new JButton("Save");
    private final JLabel errorLabel = new JLabel(); 
    
    /**
     * Creates the panel and registers it as a listener of the view model.
     *
     * @param viewModel the view model holding the review to display
     * @param controller the controller called when the user saves their edit
     */
    public EditReviewPanel(EditReviewViewModel viewModel, 
                          EditReviewController controller) {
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
        add(reviewLabel);
        add(editButton);
        add(formPanel);
        add(errorLabel);
        setAlignmentX(LEFT_ALIGNMENT);
        reviewLabel.setAlignmentX(LEFT_ALIGNMENT);
        editButton.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.setAlignmentX(LEFT_ALIGNMENT);
        errorLabel.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.setVisible(false);
       
        editButton.addActionListener(e -> {
            editButton.setVisible(false);
            ratingBox.setSelectedItem(this.viewModel.getState().getRating());
            commentsArea.setText(this.viewModel.getState().getContents());
            formPanel.setVisible(true);
        });
        
        saveButton.addActionListener(e -> {
            this.controller.execute(usernameReviewer, usernameTutor, 
                    (Integer) ratingBox.getSelectedItem(), 
                    commentsArea.getText());
        });
        
        setVisible(false);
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
     * Shows the error message if the edit failed, otherwise displays the
     * updated review and closes the form.
     */
    @Override 
    public void stateChanged() {
        final EditReviewState state = viewModel.getState();
        if (state.getErrorMessage() != null) {
            errorLabel.setText(state.getErrorMessage());
            formPanel.setVisible(true);
        }
        
        else {
            errorLabel.setText("");
            formPanel.setVisible(false);
            
            String text = state.getUsernameReviewer() + " - " + state.getDate();
            if (state.isEdited()) {
                text = text + " (edited)";
            }
            
            text = text + " - " + state.getRating() + "/5 - " + state.getContents();
            reviewLabel.setText(text);
            
            editButton.setVisible(true);
            setVisible(true);
        }
    }
}
