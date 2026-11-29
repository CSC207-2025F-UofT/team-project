package interface_adapter.browse_community;

import entity.User;

import java.util.List;

public class CommunityState {
    private User user;
    private String message;
    private int likes;
    private List<String> comments;

    public void setUser(User user) {
        this.user = user;
    }
    public User getUser() {
        return user;
    }

    public void setMessage(String message) {
        this.message = message;
    }
    public String getMessage() {
        return message;
    }

    public void setLikes(int likes) {
        this.likes = likes;
    }
    public int getLikes() {
        return likes;
    }

    public void setComments(List<String> comments) {
        this.comments = comments;
    }
    public List<String> getComments() {
        return comments;
    }
}
