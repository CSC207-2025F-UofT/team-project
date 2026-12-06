package use_case.leave_review;

import entities.User;
import entities.Tutor;
import entities.Review;
import java.time.LocalDate;

/**
 * Interactor for the leave review use case.
 * Receives the user's input from the controller, executes the use case, and
 * passes the results to the presenter.
 */
public class LeaveReviewInteractor implements LeaveReviewInputBoundary {
    private final LeaveReviewDataAccessInterface dataAccess;
    private final LeaveReviewOutputBoundary outputBoundary;

    /**
     * Creates an interactor for the leave review use case.
     * 
     * @param dataAccess the data access object used to load and save users and
     *                   tutors 
     * @param outputBoundary the presenter that receives the result
     */
    public LeaveReviewInteractor(LeaveReviewDataAccessInterface dataAccess,
                                 LeaveReviewOutputBoundary outputBoundary) {
        this.dataAccess = dataAccess;
        this.outputBoundary = outputBoundary;
    }
    
    /**
     * Validates the input, creates the review with today's date, adds it to
     * the tutor, recomputes the tutor's average rating and saves the tutor.
     * Fails if the user or tutor is unknown, the rating is not between 1 and 5,
     * or the user has already reviewed this tutor.
     *
     * @param inputData the review entered by the user
     */
    @Override
    public void execute(LeaveReviewInputData inputData) {
        User user = dataAccess.getUser(inputData.getUsernameReviewer());
        Tutor tutor = dataAccess.getTutor(inputData.getUsernameTutor());
        int rating = inputData.getRating();
        String contents = inputData.getContents();
        
        if (user == null || tutor == null) {
            outputBoundary.prepareFailView("User or tutor not found.");
            return;
        }
        if (rating < 1 || rating > 5) {
            outputBoundary.prepareFailView("Rating must be between 1 and 5.");
            return;
        }
        if (dataAccess.existsReview(inputData.getUsernameReviewer(), inputData.getUsernameTutor())) {
            outputBoundary.prepareFailView("This user already left a review.");
            return; 
        }
        
        Review review = new Review(user, tutor, rating, contents, LocalDate.now());
        tutor.addReview(review);
        
        int sum = 0;
        for (Review r : tutor.getReviews()) {
            sum = sum + r.getRating();
        }
        float newRating = (float) sum/tutor.getReviews().size();
        tutor.setRating(newRating);
        
        dataAccess.saveTutor(tutor);
        
        LeaveReviewOutputData outputData = new LeaveReviewOutputData(inputData.getUsernameReviewer(), rating, contents, review.getDate(), newRating);
        outputBoundary.prepareSuccessView(outputData);
    }
    
}
