package interface_adapter.browse_community;

import entity.CommunityPost;
import entity.User;

import java.util.List;

public class CommunityState {
    private User user;
    private String message;
    private List<String> likes;
    private List<String> comments;
    private List<CommunityPost> posts;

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

    public void setLikes(List<String> likes) {
        this.likes = likes;
    }
    public List<String> getLikes() {
        return likes;
    }

    public void setComments(List<String> comments) {
        this.comments = comments;
    }
    public List<String> getComments() {
        return comments;
    }

    public void setPosts(List<CommunityPost> posts) {
        this.posts = posts;
    }
    public List<CommunityPost> getPosts() {
        return posts;
    }
}
