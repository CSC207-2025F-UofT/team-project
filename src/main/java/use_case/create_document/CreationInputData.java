package use_case.create_document;

import entity.User;

public class CreationInputData {

    private final String documentName;
    private final String creatorName;

    public CreationInputData(String documentName, String creatorName) {
        this.documentName = documentName;
        this.creatorName = creatorName;
    }

    public String getDocumentName() {
        return documentName;
    }

    public String getCreatorName() {
        return creatorName;
    }
}
