package use_case.leave_review;

import entities.Tutor;
import entities.User;

import java.util.Collection;

/**
 * Allows LeaveReviewInteractor to retrieve and save data.
 */
public interface LeaveReviewDataAccessInterface {
    /**
     * Returns the user with the given username.
     *
     * @param usernameUser the username to look up
     * @return the user, or null if none exists
     */
    User getUser(String usernameUser);

    /**
     * Returns the tutor with the given username.
     * 
     * @param usernameTutor the username to look up
     * @return the tutor, or null if none exists
     */
    Tutor getTutor(String usernameTutor);
    
    /**
     * Checks whether this user has already reviewed this tutor.
     *
     * @param usernameUser the reviewer's username
     * @param usernameTutor the tutor's username
     * @return true if a review already exists
     */
    boolean existsReview(String usernameUser, String usernameTutor);

    /**
     * Saves the tutor, including its new review and updated rating.
     * 
     * @param tutor the tutor to save
     */
    void saveTutor(Tutor tutor);

}
