package use_case.create_shared_document;

import entity.Document;
import entity.User;

public interface CreateSharedDocumentDataAccessInterface {

    boolean userExistsByName(String username);

    User getUser(String username);

    boolean existsByName(String documentName);

    void save(Document document);

    void setCurrentUsername(String username);
}
