package use_case.explore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Output Data for the Explore Use Case: each user's photos, grouped by username.
 */
public class ExploreOutputData {
    private final Map<String, List<PhotoOutputData>> photosByUser;

    /**
     * Creates an ExploreOutputData with given photos grouped by user.
     * @param photosByUser Each username mapped to that user's photos. The order of the map is kept.
     */
    public ExploreOutputData(Map<String, List<PhotoOutputData>> photosByUser) {
        this.photosByUser = new LinkedHashMap<>();
        for (Map.Entry<String, List<PhotoOutputData>> entry : photosByUser.entrySet()) {
            this.photosByUser.put(entry.getKey(), new ArrayList<>(entry.getValue()));
        }
    }

    /**
     * Gets the usernames of all users who have shared photos, in display order.
     * @return The usernames, in display order.
     */
    public List<String> getUsernames() {
        return new ArrayList<>(this.photosByUser.keySet());
    }

    /**
     * Gets the photos shared by the given user, newest first.
     * @param username The username of the user.
     * @return The user's photos, newest first, or an empty list if the user has no photos.
     */
    public List<PhotoOutputData> getPhotos(String username) {
        return Collections.unmodifiableList(
                this.photosByUser.getOrDefault(username, Collections.emptyList()));
    }
}
