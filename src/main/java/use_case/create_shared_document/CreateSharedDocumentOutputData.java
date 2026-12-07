package use_case.create_shared_document;

public class CreateSharedDocumentOutputData {

    private final String username;
    private final String documentName;
    private final String contents;

    public CreateSharedDocumentOutputData(String username, String documentName, String contents) {
        this.username = username;
        this.documentName = documentName;
        this.contents = contents;
    }

    public String getUsername() {
        return username;
    }

    public String getDocumentName() {
        return documentName;
    }

    public String getContents() {
        return contents;
    }
}
