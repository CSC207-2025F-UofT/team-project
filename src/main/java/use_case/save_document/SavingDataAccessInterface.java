package use_case.save_document;

import entity.Document;
import entity.User;

public interface SavingDataAccessInterface {
    /**
     * Saves the document.
     * @param document the document to save
     */
    void save(Document document);

    /**
     * Gets the document with the given name
     * @param documentName the name of the document
     * @return the document
     */
    Document get(String documentName);
}
