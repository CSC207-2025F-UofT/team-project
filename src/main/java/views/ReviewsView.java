package views;
import interface_adapter.Reviews.ReviewsViewModel;
import interface_adapter.Reviews.ReviewsState;
import interface_adapter.Reviews.ReviewsController;
import interface_adapter.Reviews.ReviewsViewModelListener;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Displays movie reviews or an error in a scrollable panel
 */
public class ReviewsView extends JPanel implements ReviewsViewModelListener {
    private final ReviewsViewModel reviewsViewModel;
    private final ReviewsController reviewsController;
    private final JTextArea reviewsArea = new JTextArea();

    /**
     * Creates a ReviewsView with the dependencies required for its operation
     *
     * @param reviewsViewModel the view model for reviews results
     * @param reviewsController the controller for review retrieval
     */
    public ReviewsView(ReviewsViewModel reviewsViewModel, ReviewsController reviewsController){
        this.reviewsViewModel = reviewsViewModel;
        this.reviewsController = reviewsController;

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20,25,20,25));
        setBackground(new Color(240,249,250));

        JLabel title = new JLabel("Movie Reviews");
        title.setFont(new Font("Verdana", Font.BOLD,26));
        title.setBorder(BorderFactory.createEmptyBorder(0,0,15,0));

        reviewsArea.setEditable(false);
        reviewsArea.setLineWrap(true);
        reviewsArea.setWrapStyleWord(true);
        reviewsArea.setFont(new Font("SansSerif",Font.PLAIN,15));
        reviewsArea.setMargin(new Insets(15,15,15,15));
        reviewsArea.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(reviewsArea);

        add(title, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        reviewsViewModel.addListener(this);
    }

    /**
     * Refreshes the displayed fields from the current view model state
     */
    @Override
    public void stateChanged(){
        ReviewsState state = reviewsViewModel.getState();

        if(!state.getErrorMessage().isEmpty()){
            reviewsArea.setText(state.getErrorMessage());
            reviewsArea.setCaretPosition(0);
            return;
        }
        List<String> reviews = state.getReviews();

        if(reviews.isEmpty()){
            reviewsArea.setText("No reviews");
        } else {
            reviewsArea.setText(String.join("\n\n----------------------------------------------\n\n", reviews));
        }
        reviewsArea.setCaretPosition(0);
    }

}
