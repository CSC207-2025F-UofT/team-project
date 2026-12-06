package use_case.edit_review;

import entities.Tutor;

/**
 * Allows EditReviewInteractor to retrieve and save data.
 */
public interface EditReviewDataAccessInterface {
    
    /**
     * Returns the tutor with the given username.
     * 
     * @param usernameTutor the username to look up
     * @return the tutor, or null if none exists
     */
    Tutor getTutor(String usernameTutor);
    
    /**
     * Saves the tutor, including its edited review and updated rating.
     * 
     * @param tutor the tutor to save
     */
    void saveTutor(Tutor tutor);
}
