package use_case.browse_community;

import entity.CommunityPost;

import java.util.List;

public interface BrowseCommunityDataAccessInterface {
    /**
     * Returns the lists of community posts used in loading projects in community collage
     * @return community posts
     */
    List<CommunityPost> getPosts();

    /**
     * Returns the list of people who liked the post, given id for which project to search for
     * @param projectId id of the project
     * @return list of user's id who liked the post
     */
    List<String> getLikes(String projectId);

    /**
     * Updates the liked list in the database
     * @param projectId the id of the project's like to modify
     * @param likes updated list of likes
     */
    void updateLikes(String projectId, List<String> likes);

    /**
     * Returns the list of people who commented on the post, given id for which project to search for
     * @param projectId id of the project
     * @return list of string comments in the project
     */
    List<String> getComments(String projectId);

    /**
     * Updates the comments in the database
     * @param projectId the id of the project's comment to modify
     * @param comments updated list of comments
     */
    void updateComments(String projectId, List<String> comments);
}
