package data_access;

import java.util.ArrayList;
import java.util.List;

import entity.Post;
import use_case.explore.ExploreDataAccessInterface;
import use_case.upload.UploadDataAccessInterface;

/**
 * In-memory implementation of the post DAO, used for testing.
 * Nothing is saved to a file, and no image files are copied.
 */
public class
InMemoryPostDataAccessObject implements UploadDataAccessInterface,
        ExploreDataAccessInterface {

    private final List<Post> posts = new ArrayList<>();

    /**
     * Saves the post in memory.
     * @param post The post to save.
     */
    @Override
    public void save(Post post) {
        posts.add(post);
    }

    /**
     * Gets all saved posts.
     * @return A copy of the list of saved posts.
     */
    @Override
    public List<Post> getAllPosts() {
        return new ArrayList<>(posts);
    }
}
