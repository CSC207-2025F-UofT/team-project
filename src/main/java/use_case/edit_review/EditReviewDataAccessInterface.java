package use_case.edit_review;

import entities.Tutor;

public interface EditReviewDataAccessInterface {
    
    Tutor getTutor(String usernameTutor);
    
    void saveTutor(Tutor tutor);
}
