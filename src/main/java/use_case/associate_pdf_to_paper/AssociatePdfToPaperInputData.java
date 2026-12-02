package use_case.associate_pdf_to_paper;

public class AssociatePdfToPaperInputData {
    private final String paperUrl;
    private final String pdfId;

    public AssociatePdfToPaperInputData(String paperUrl, String pdfId) {
        this.paperUrl = paperUrl;
        this.pdfId = pdfId;
    }

    public String getPaperUrl() {
        return this.paperUrl;
    }

    public String getPdfId() {
        return this.pdfId;
    }
}