package use_case.delete_pdf;

/**
 * The data the use case sends OUT after a successful delete.
 */
public class DeletePdfOutputData {
    private final String pdfId;
    private final String fileName;
    private final String detachedPaperTitle; // the paper it was removed from, or null

    public DeletePdfOutputData(String pdfId, String fileName, String detachedPaperTitle) {
        this.pdfId = pdfId;
        this.fileName = fileName;
        this.detachedPaperTitle = detachedPaperTitle;
    }

    public String getPdfId() {
        return pdfId;
    }

    public String getFileName() {
        return fileName;
    }

    /** Null if the PDF wasn't attached to any paper. */
    public String getDetachedPaperTitle() {
        return detachedPaperTitle;
    }
}
