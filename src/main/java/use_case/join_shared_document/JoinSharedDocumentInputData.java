package use_case.join_shared_document;

public class JoinSharedDocumentInputData {

    private final String username;
    private final String password;
    private final String documentName;
    private final String documentPassword;

    public JoinSharedDocumentInputData(String username, String password,
                 String documentName, String documentPassword) {
        this.username = username;
        this.password = password;
        this.documentName = documentName;
        this.documentPassword = documentPassword;
    }

    String getUsername() {
        return username;
    }

    String getPassword() {
        return password;
    }

    String getDocumentName() {
        return documentName;
    }

    String getDocumentPassword() {
        return documentPassword;
    }
}
