
package use_case.CommentsAndRatings;

import entities.FilmFeedback;

import java.util.ArrayList;
import java.util.List;
import java.io.IOException;

/**
 * Retrieves movie reviews and reports success or retrieval errors.
 */
public class CommentsAndRatingsInteractor
        implements CommentsAndRatingsInputBoundary {

    /**
     * The data access interface for retrieving movie reviews.
     */
    private final CommentsAndRatingsDataAccessInterface
            reviewsDataAccessObject;

    /**
     * The output boundary for the CommentsAndRatings Use Case.
     */
    private final CommentsAndRatingsOutputBoundary reviewsPresenter;

    /**
     * Creates CommentsAndRatingsInteractor with the required dependencies.
     *
     * @param dataAccessObject the review retrieval interface
     * @param presenter the output boundary for this use case
     */
    public CommentsAndRatingsInteractor(
            final CommentsAndRatingsDataAccessInterface dataAccessObject,
            final CommentsAndRatingsOutputBoundary presenter) {
        this.reviewsDataAccessObject = dataAccessObject;
        this.reviewsPresenter = presenter;
    }

    /**
     * Retrieves reviews for the selected movie
     * and prepares the output data for presentation.
     *
     * @param inputData the input data containing the movie ID
     */
    @Override
    public void execute(final CommentsAndRatingsInputData inputData) {
        try {
            List<FilmFeedback> reviews = getReviews(inputData);

            List<CommentsAndRatingsOutputData.CommentEntry> entries =
                    createOutputEntries(reviews);

            reviewsPresenter.prepareSuccessView(
                    new CommentsAndRatingsOutputData(entries));

        } catch (IOException e) {
            reviewsPresenter.prepareFailView("Failed to retrieve reviews");
        }
    }

    /**
     * Retrieves movie reviews from the data access interface.
     *
     * @param inputData the input data containing the movie ID
     * @return a list of FilmFeedback entities
     * @throws IOException if the reviews cannot be retrieved
     */
    private List<FilmFeedback> getReviews(
            final CommentsAndRatingsInputData inputData)
            throws IOException {

        return reviewsDataAccessObject.getCommentsAndRatings(
                inputData.getMovieId());
    }

    /**
     * Converts FilmFeedback entities into comment entries for the output data.
     *
     * @param reviews the list of movie reviews
     * @return a list of formatted comment entries
     */
    private static List<CommentsAndRatingsOutputData.CommentEntry>
    createOutputEntries(final List<FilmFeedback> reviews) {

        List<CommentsAndRatingsOutputData.CommentEntry> entries =
                new ArrayList<>();

        for (FilmFeedback review : reviews) {
            entries.add(new CommentsAndRatingsOutputData.CommentEntry(
                    review.getAuthor(),
                    review.getContent(),
                    review.getRating()));
        }

        return entries;
    }
}
