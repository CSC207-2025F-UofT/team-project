package use_case;

import entity.CommunityPost;
import entity.Project;

import java.util.List;

/**
 * DAO interface recording project in community data for the Publish Project Use Case.
 */
public interface CommunityDataAccessInterface {

    /**
     * Convert the project into savable data and save it.
     * @param project the project to save
     * @param projectId the id of the project to save
     * @param name the name of the project to save
     * @param description the description of the project to save
     * @param userId the id of the user who is saving
     * @param displayName the display name of the user who is saving
     */
    void addToCommunity(Project project, String projectId, String name, String description, String userId, String displayName);

    /**
     * Modify the community file and update the project according to its id.
     * @param project the project to save
     * @param projectId the id of the project to save
     * @param name the name of the project to save
     * @param description the description of the project to save
     * @param userId the id of the user who is saving
     * @param displayName the display name of the user who is saving
     */
    void modifyInCommunity(Project project, String projectId, String name, String description, String userId, String displayName);

    /**
     * Returns the lists of community posts used in loading projects in community collage
     * @return community posts
     */
    List<CommunityPost> getAllCommunityPosts();

    /**
     * Returns the list of people who liked the post, given id for which project to search for
     * @param projectId id of the project
     * @return list of user's id who liked the post
     */
    List<String> getLikesFromCommunity(String projectId);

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
    List<String> getCommentsFromCommunity(String projectId);

    /**
     * Updates the comments in the database
     * @param projectId the id of the project's comment to modify
     * @param comments updated list of comments
     */
    void updateComments(String projectId, List<String> comments);
}
