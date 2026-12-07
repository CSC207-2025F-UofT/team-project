package use_case.journal;

import java.io.IOException;

/**
 * Keeps a copy of each photo the user attaches, so the journal still shows it if the original file moves.
 */
public interface PhotoStorage {

    // Copies the image into app storage and returns the copy's path.
    // A photo that is already in storage is returned unchanged.
    String store(String sourcePath) throws IOException;
}
