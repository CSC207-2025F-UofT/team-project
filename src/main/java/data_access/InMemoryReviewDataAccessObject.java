package data_access;

import entities.Review;
import entities.Tutor;
import entities.User;
import use_case.edit_review.EditReviewDataAccessInterface;
import use_case.leave_review.LeaveReviewDataAccessInterface;

import java.util.HashMap;
import java.util.Map;

/**
 * In-memory implementation of the data access interfaces for the leave
 * and edit review use cases. Stores users and tutors (with their reviews)
 * in maps keyed by username. Data is lost when the app closes!!!
 */
public class InMemoryReviewDataAccessObject implements LeaveReviewDataAccessInterface, 
        EditReviewDataAccessInterface {
    private final Map<String, User> users = new HashMap<>();
    private final Map<String, Tutor> tutors = new HashMap<>();

    @Override
    public User getUser(String usernameUser) {
        return users.get(usernameUser);
    } 
    
    @Override
    public Tutor getTutor(String usernameTutor) {
        return tutors.get(usernameTutor);
    }
    
    @Override
    public boolean existsReview(String usernameUser, String usernameTutor) {
        Tutor tutor = getTutor(usernameTutor);
        if (tutor == null) { 
            return false; 
        }
        for (Review review : tutor.getReviews()) {
            if (review.getReviewer().getUsername().equals(usernameUser)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public void saveTutor(Tutor tutor) {
        tutors.put(tutor.getUsername(), tutor);
    }
    
    /**
     * Saves a user so they can leave reviews.
     * Used to add test data!
     *
     * @param user the user to save
     */
    public void saveUser(User user) {
        users.put(user.getUsername(), user);
    }

    public Map<String, Tutor> getTutors() {
        return tutors;
    }
}
