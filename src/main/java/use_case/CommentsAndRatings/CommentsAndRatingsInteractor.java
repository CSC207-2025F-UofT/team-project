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
     * Executes the CommentsAndRatings Use Case
     * @param inputData the input data for the use case
     */
    @Override
    public void execute(CommentsAndRatingsInputData inputData){
        int movieId = inputData.getMovieId();
        try {
            List<FilmFeedback> reviews = reviewsDataAccessObject.getCommentsAndRatings(movieId);
            List<CommentsAndRatingsOutputData.CommentEntry> entries = new ArrayList<>();
            for (FilmFeedback review : reviews) {
                entries.add(new CommentsAndRatingsOutputData.CommentEntry(
                        review.getAuthor(), review.getContent(), review.getRating()));
            }
            reviewsPresenter.prepareSuccessView(new CommentsAndRatingsOutputData(entries));
        } catch (IOException e){
            reviewsPresenter.prepareFailView("Failed to retrieve reviews");
        }
    }
}
