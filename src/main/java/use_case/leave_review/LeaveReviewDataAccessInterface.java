package use_case.leave_review;

import entity.Review;
import entity.Tutor;
import entity.User;

public interface LeaveReviewDataAccessInterface {
    
    User getUser(String usernameUser); 
    
    Tutor getTutor(String usernameTutor);
    
    boolean existsReview(String usernameUser, String usernameTutor);
    
    void saveTutor(Tutor tutor);
    

}
