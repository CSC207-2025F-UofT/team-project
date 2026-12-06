package database;

import entities.Review;
import entities.Tutor;
import entities.User;
import use_case.edit_review.EditReviewDataAccessInterface;
import use_case.leave_review.LeaveReviewDataAccessInterface;

import java.util.HashMap;
import java.util.Map;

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
    * For testing. 
    */
    public void saveUser(User user) {
        users.put(user.getUsername(), user);
    }
}
