package entity;

import java.util.List;

public class CommunityPost {
    private final String projectId;
    private final String title;
    private final String description;
    private final String projectFilePath;
    private final List<String> likes;
    private final List<String> comments;
    private final String authorUserId;
    private final String authorDisplayName;

    public CommunityPost(String projectId, String title, String description, String projectFilePath,
                         List<String> likes, List<String> comments, String authorUserId, String authorDisplayName) {
        this.projectId = projectId;
        this.title = title;
        this.description = description;
        this.projectFilePath = projectFilePath;
        this.likes = likes;
        this.comments = comments;
        this.authorUserId = authorUserId;
        this.authorDisplayName = authorDisplayName;
    }

    public String getProjectId() {
        return projectId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getProjectFilePath() {
        return projectFilePath;
    }

    public List<String> getLikes() {
        return likes;
    }

    public List<String> getComments() {
        return comments;
    }

    public String getAuthorUserId() {
        return authorUserId;
    }

    public String getAuthorDisplayName() {
        return authorDisplayName;
    }
}
