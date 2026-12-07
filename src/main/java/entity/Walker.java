package entity;

import java.util.List;
import java.util.Set;

/**
 * A user, with the routes they saved already looked up.
 *
 * @param id the user's id
 * @param username the user's username
 * @param friendIds the ids of the user's friends
 * @param savedRoutes the routes the user saved
 */
public record Walker(String id, String username, Set<String> friendIds,
                     List<WalkRoute> savedRoutes) {

    /** Makes the collections unmodifiable. */
    public Walker {
        friendIds = Set.copyOf(friendIds);
        savedRoutes = List.copyOf(savedRoutes);
    }
}
