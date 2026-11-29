package use_case.open_document;

import entity.User;

public class OpeningInputData {

    private final String documentName;
    private final String accessorName;

    public OpeningInputData(String documentName, String accessorName) {
        this.documentName = documentName;
        this.accessorName = accessorName;
    }

    String getDocumentName() {
        return documentName;
    }

    String getAccessorName() {
        return accessorName;
    }
}
