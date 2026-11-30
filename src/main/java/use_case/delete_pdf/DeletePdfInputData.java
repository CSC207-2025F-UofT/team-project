package use_case.delete_pdf;

/**
 * The data the controller passes INTO the DeletePdf use case.
 * The confirmation dialog (steps 3-4) happens in the view BEFORE this is called,
 * so by the time the use case runs, the user has already confirmed.
 */
public class DeletePdfInputData {
    private final String userId; // the logged-in user
    private final String pdfId;  // the PDF to delete

    public DeletePdfInputData(String userId, String pdfId) {
        this.userId = userId;
        this.pdfId = pdfId;
    }

    public String getUserId() {
        return userId;
    }

    public String getPdfId() {
        return pdfId;
    }
}
