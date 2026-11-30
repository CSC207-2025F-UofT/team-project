package use_case.open_pdf;

/**
 * The data the controller passes INTO the OpenPdf use case.
 * Opening from a paper works the same way: the view passes paper.getPdfId().
 */
public class OpenPdfInputData {
    private final String userId; // the logged-in user
    private final String pdfId;  // the PDF they clicked "Open PDF" on

    public OpenPdfInputData(String userId, String pdfId) {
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
