package use_case.open_document;

import entity.Document;
import entity.User;

import java.util.List;

public interface OpeningDataAccessInterface {

    /**
     * Checks if the given document name exists.
     * @param documentName the document name to look for
     * @return true if a document with the given name exists; false otherwise
     */
    boolean existsByName(String documentName);

    /**
     * Checks whether a user exists.
     */
    boolean userExistsByName(String name);

    /**
     * Saves the document.
     * @param document the document to save
     */
    void save(Document document);

    Document get(String name);

    /**
     * Gets the user with the given name
     * @param username the name of the user
     * @return the user
     */
    User getUser(String username);

    /**
     * Gets a list of the documents the given user can access
     * @param username
     * @return the names of the documents the user can access
     */
    List<String> getAccessibleDocumentNames(String username);
}
