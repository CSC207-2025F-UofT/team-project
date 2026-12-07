package use_case.open_pdf;

public class OpenPdfInputData {
    private final String pdfId;

    public OpenPdfInputData(String pdfId) {
        this.pdfId = pdfId;
    }

    public String getPdfId() {
        return this.pdfId;
    }
}