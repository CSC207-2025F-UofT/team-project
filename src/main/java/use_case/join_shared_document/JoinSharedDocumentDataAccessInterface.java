package use_case.join_shared_document;

import entity.Document;
import entity.User;

public interface JoinSharedDocumentDataAccessInterface {

    boolean userExistsByName(String username);

    User getUser(String username);

    boolean existsByName(String documentName);

    Document get(String documentName);

    void save(Document document);

    void setCurrentUsername(String username);
}
