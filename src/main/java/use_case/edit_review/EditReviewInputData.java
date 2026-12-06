package use_case.edit_review;

public class EditReviewInputData {
    private final String usernameReviewer;
    private final String usernameTutor;
    private final int rating;
    private final String contents;
    
    public EditReviewInputData(String usernameReviewer, String usernameTutor, 
                               int rating, String contents) {
        this.usernameReviewer = usernameReviewer;
        this.usernameTutor = usernameTutor;
        this.rating = rating;
        this.contents = contents;
    }
    
    public String getUsernameReviewer() { return this.usernameReviewer; }
    
    public String getUsernameTutor() { return this.usernameTutor; }
    
    public int getRating() { return this.rating; }
    
    public String getContents() { return this.contents; }
    
    
}
