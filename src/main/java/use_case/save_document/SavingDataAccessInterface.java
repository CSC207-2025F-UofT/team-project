package use_case.save_document;

import entity.Document;
import entity.User;

public interface SavingDataAccessInterface {

    /**
     * Checks if the given document name exists.
     * @param documentName the document name to look for
     * @return true if a document with the given name exists; false otherwise
     */
    boolean existsByName(String documentName);

    /**
     * Checks if the given username exists.
     * @param username the username to look for
     * @return true if a user with the given name exists; false otherwise
     */
    boolean userExistsByName(String username);

    /**
     * Saves the document.
     * @param document the document to save
     */
    void save(Document document);

    /**
     * Saves the user.
     * @param user the user to save
     */
    void save(User user);

    /**
     * Gets the document with the given name
     * @param documentName the name of the document
     * @return the document
     */
    Document get(String documentName);

    /**
     * Gets the user with the given name
     * @param username the name of the user
     * @return the user
     */
    User getUser(String username);
}
