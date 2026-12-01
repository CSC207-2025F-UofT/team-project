package use_case.save_document;

import entity.Document;
import entity.User;

public class SavingInputData {

    private final String documentName;
    private final String contents;

    public SavingInputData(String documentName, String contents) {

        this.documentName = documentName;
        this.contents = contents;
    }

    public String getDocumentName() {
        return documentName;
    }

    public String getContents() {
        return contents;
    }
}
