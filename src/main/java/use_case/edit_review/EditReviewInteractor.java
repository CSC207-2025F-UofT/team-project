package use_case.edit_review;

import entities.Review;
import entities.Tutor;

import java.time.LocalDate;

public class EditReviewInteractor implements EditReviewInputBoundary {
    private final EditReviewDataAccessInterface dataAccess;
    private final EditReviewOutputBoundary outputBoundary;
    
    public EditReviewInteractor(EditReviewDataAccessInterface dataAccess, 
                                EditReviewOutputBoundary outputBoundary) {
        this.dataAccess = dataAccess;
        this.outputBoundary = outputBoundary;
    }
    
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
        review.setDate(LocalDate.now());
        
        int sum = 0;
        for (Review r : tutor.getReviews()) {
            sum = sum + r.getRating();
        }
        float newRating = (float) sum/tutor.getReviews().size();
        tutor.setRating(newRating);
        
        dataAccess.saveTutor(tutor);
        
        EditReviewOutputData outputData = new EditReviewOutputData(inputData.getUsernameReviewer(), rating, inputData.getContents(), review.getDate(), newRating);
        outputBoundary.prepareSuccessView(outputData);
    }
}
