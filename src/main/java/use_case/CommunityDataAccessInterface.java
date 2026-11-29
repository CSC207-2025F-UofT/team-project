package use_case;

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

    List<String> getLikesFromCommunity(String id);
    void updateLikes(String id, List<String> likes);

    List<String> getCommentsFromCommunity(String id);
    void updateComments(String id, List<String> comments);
}
