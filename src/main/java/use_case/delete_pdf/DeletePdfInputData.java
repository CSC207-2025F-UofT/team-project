package use_case.delete_pdf;

public class DeletePdfInputData {
    private final String pdfId;

    public DeletePdfInputData(String pdfId) {
        this.pdfId = pdfId;
    }

    public String getPdfId() {
        return this.pdfId;
    }
}