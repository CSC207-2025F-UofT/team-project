package data_access;

/**
 * Thrown when the saved papers or PDFs can't be read from, or written to, their folder on disk.
 * The message says which folder or file needs attention, so it can be shown to the user as is.
 */
public class LibraryStorageException extends RuntimeException {
    public LibraryStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}