package use_case;

import entity.User;

public class UserSession {
    private User currentUser;

    public void setCurrentUser(User user){
        this.currentUser = user;
    }

    public User getCurrentUser(){
        return this.currentUser;
    }

    public void clearSession(){
        this.currentUser = null;
    }
}
