package use_case.edit_review;

import entities.Review;
import entities.Tutor;

/**
 * Interactor for the edit review use case.
 * Receives the user's input from the controller, executes the use case, and
 * passes the results to the presenter.
 */
public class EditReviewInteractor implements EditReviewInputBoundary {
    private final EditReviewDataAccessInterface dataAccess;
    private final EditReviewOutputBoundary outputBoundary;
    
    /**
     * Creates an interactor for the edit review use case.
     * 
     * @param dataAccess the data access object used to load and save tutors
     * @param outputBoundary the presenter that receives the result
     */
    public EditReviewInteractor(EditReviewDataAccessInterface dataAccess, 
                                EditReviewOutputBoundary outputBoundary) {
        this.dataAccess = dataAccess;
        this.outputBoundary = outputBoundary;
    }
    
    /**
     * Validates the input, finds the user's existing review of this tutor,
     * updates its rating and contents, recomputes the tutor's
     * average rating and saves the tutor.
     * Fails if the tutor is unknown, the rating is not between 1 and 5,
     * or the user has not reviewed this tutor yet.
     *
     * @param inputData the updated review entered by the user
     */
    @Override
    public void execute(EditReviewInputData inputData) {
        Tutor tutor = dataAccess.getTutor(inputData.getUsernameTutor());
        int rating = inputData.getRating();
        
        if (tutor == null) {   
            outputBoundary.prepareFailView("Tutor not found.");
            return;
        }
        if (rating < 1 || rating > 5) {
            outputBoundary.prepareFailView("Rating must be between 1 and 5.");
            return;
        }
        
        Review review = null;
        
        for (Review r : tutor.getReviews()) {
            if (r.getReviewer().getUsername().equals(inputData.getUsernameReviewer())) {
                review = r;
                break;
            }
        }
        if (review == null) {
            outputBoundary.prepareFailView("You haven't reviewed this tutor yet.");
            return;
        }
        
        review.setRating(rating);
        review.setContents(inputData.getContents());
        
        int sum = 0;
        for (Review r : tutor.getReviews()) {
            sum = sum + r.getRating();
        }
        float newRating = (float) sum/tutor.getReviews().size();
        tutor.setRating(newRating);
        
        dataAccess.saveTutor(tutor);
        
        EditReviewOutputData outputData = new EditReviewOutputData(inputData.getUsernameReviewer(), rating, inputData.getContents(), review.getDate(), newRating, review.isEdited());
        outputBoundary.prepareSuccessView(outputData);
    }
}
