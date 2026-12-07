
package view;

import interface_adapter.CommentsAndRatings.CommentsAndRatingsViewModel;
import interface_adapter.CommentsAndRatings.CommentsAndRatingsState;
import interface_adapter.CommentsAndRatings.CommentsAndRatingsController;
import interface_adapter.CommentsAndRatings.CommentsAndRatingsViewModelListener;

import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.BorderFactory;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;
import java.util.List;

/**
 * Displays movie reviews or an error in a scrollable panel.
 */
public class CommentsAndRatingsView extends JPanel
        implements CommentsAndRatingsViewModelListener {

    /** The vertical padding of the panel. */
    private static final int VERTICAL_PADDING = 20;

    /** The horizontal padding of the panel. */
    private static final int HORIZONTAL_PADDING = 25;

    /** The red component of the background color. */
    private static final int BACKGROUND_RED = 240;

    /** The green component of the background color. */
    private static final int BACKGROUND_GREEN = 249;

    /** The blue component of the background color. */
    private static final int BACKGROUND_BLUE = 250;

    /** The font size of the title. */
    private static final int TITLE_FONT_SIZE = 26;

    /** The padding below the title. */
    private static final int TITLE_BOTTOM_PADDING = 15;

    /** The font size of the review text. */
    private static final int REVIEW_FONT_SIZE = 15;

    /** The margin around the review text. */
    private static final int REVIEW_MARGIN = 15;

    /** The separator between displayed reviews. */
    private static final String REVIEW_SEPARATOR =
            "\n\n----------------------------------------------\n\n";

    /** The view model for review results. */
    private final CommentsAndRatingsViewModel reviewsViewModel;

    /** The controller for review retrieval. */
    private final CommentsAndRatingsController reviewsController;

    /** The text area displaying movie reviews. */
    private final JTextArea reviewsArea = new JTextArea();

    /**
     * Creates a CommentsAndRatingsView with the required dependencies.
     *
     * @param viewModel the view model for review results
     * @param controller the controller for review retrieval
     */
    public CommentsAndRatingsView(
            final CommentsAndRatingsViewModel viewModel,
            final CommentsAndRatingsController controller) {

        this.reviewsViewModel = viewModel;
        this.reviewsController = controller;

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(
                VERTICAL_PADDING, HORIZONTAL_PADDING,
                VERTICAL_PADDING, HORIZONTAL_PADDING));

        setBackground(new Color(
                BACKGROUND_RED, BACKGROUND_GREEN, BACKGROUND_BLUE));

        JLabel title = new JLabel("Movie Reviews");
        title.setFont(new Font("Verdana", Font.BOLD, TITLE_FONT_SIZE));
        title.setBorder(BorderFactory.createEmptyBorder(
                0, 0, TITLE_BOTTOM_PADDING, 0));

        reviewsArea.setEditable(false);
        reviewsArea.setLineWrap(true);
        reviewsArea.setWrapStyleWord(true);
        reviewsArea.setFont(
                new Font("SansSerif", Font.PLAIN, REVIEW_FONT_SIZE));
        reviewsArea.setMargin(new Insets(
                REVIEW_MARGIN, REVIEW_MARGIN,
                REVIEW_MARGIN, REVIEW_MARGIN));
        reviewsArea.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(reviewsArea);

        add(title, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        reviewsViewModel.addListener(this);
    }

    /**
     * Refreshes the displayed fields from the current view model state.
     */
    @Override
    public void stateChanged() {
        CommentsAndRatingsState state = reviewsViewModel.getState();

        if (!state.getErrorMessage().isEmpty()) {
            reviewsArea.setText(state.getErrorMessage());
            reviewsArea.setCaretPosition(0);
            return;
        }

        List<String> reviews = state.getCommentsAndRatings();

        if (reviews.isEmpty()) {
            reviewsArea.setText("No reviews");
        } else {
            reviewsArea.setText(
                    String.join(REVIEW_SEPARATOR, reviews));
        }

        reviewsArea.setCaretPosition(0);
    }
}
