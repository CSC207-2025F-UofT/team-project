package use_case.upload;

import java.io.IOException;

import entity.Post;

/**
 * DAO interface for the Upload Use Case.
 */
public interface UploadDataAccessInterface {
    /**
     * Saves the post and its image.
     * @param post The post to save. Its image path points to the file the user selected.
     * @throws IOException If the image file cannot be read or the post cannot be saved.
     */
    void save(Post post)
            throws IOException;
}
