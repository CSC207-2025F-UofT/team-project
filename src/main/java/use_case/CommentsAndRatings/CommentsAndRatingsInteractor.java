package use_case.CommentsAndRatings;

import entities.FilmFeedback;
import java.util.ArrayList;
import java.util.List;
import java.io.IOException;

/**
 *  Retrieves movie reviews and reports success or retrieval errors
 */
public class CommentsAndRatingsInteractor implements CommentsAndRatingsInputBoundary{
    private final CommentsAndRatingsDataAccessInterface reviewsDataAccessObject;
    private final CommentsAndRatingsOutputBoundary reviewsPresenter;

    /**
     * Creates CommentsAndRatingsInteractor with dependencies required for its operation
     *
     * @param reviewsDataAccessObject the review retrieval interface
     * @param reviewsPresenter the output boundary for the CommentsAndRatings Use Case
     */
    public CommentsAndRatingsInteractor(CommentsAndRatingsDataAccessInterface reviewsDataAccessObject, CommentsAndRatingsOutputBoundary reviewsPresenter){
        this.reviewsDataAccessObject = reviewsDataAccessObject;
        this.reviewsPresenter  = reviewsPresenter;
    }

    /**
     *  Retrieves reviews for the selected movie and prepares the output data for presentation
     * @param inputData the input data containing movie ID
     */
    @Override
    public void execute(CommentsAndRatingsInputData inputData) {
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
     * Retrieves movie reviews from the data access interface
     *
     * @param inputData the input data containing the movie ID
     * @return a list of FilmFeedback entities
     * @throws IOException if the reviews cannot be retrieved
     */
    private List<FilmFeedback> getReviews(
            CommentsAndRatingsInputData inputData) throws IOException {

        return reviewsDataAccessObject.getCommentsAndRatings(
                inputData.getMovieId());
    }

    /**
     * Converts FilmFeedback entities into comment entries for the output data
     *
     * @param reviews the list of movie reviews
     * @return a list of formatted comment entries
     */
    private static List<CommentsAndRatingsOutputData.CommentEntry> createOutputEntries(List<FilmFeedback> reviews) {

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
