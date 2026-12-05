package use_case.leave_review;

import entities.Review;
import entities.Tutor;
import entities.User;

public interface LeaveReviewDataAccessInterface {
    
    User getUser(String usernameUser); 
    
    Tutor getTutor(String usernameTutor);
    
    boolean existsReview(String usernameUser, String usernameTutor);
    
    void saveTutor(Tutor tutor);
    

}
