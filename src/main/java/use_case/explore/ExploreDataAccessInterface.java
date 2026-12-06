package use_case.explore;

import java.io.IOException;
import java.util.List;

import entity.Post;

/**
 * DAO interface for the Explore Use Case.
 */
public interface ExploreDataAccessInterface {
    /**
     * Gets all shared posts, including mock posts and posts uploaded by users.
     * @return All shared posts, in no particular order.
     * @throws IOException If the posts cannot be read.
     */
    List<Post> getAllPosts() throws IOException;
}
