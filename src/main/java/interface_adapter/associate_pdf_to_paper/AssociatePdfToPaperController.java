package interface_adapter.associate_pdf_to_paper;

import use_case.associate_pdf_to_paper.AssociatePdfToPaperInputBoundary;
import use_case.associate_pdf_to_paper.AssociatePdfToPaperInputData;

public class AssociatePdfToPaperController {
    private final AssociatePdfToPaperInputBoundary associatePdfToPaperUseCaseInteractor;

    public AssociatePdfToPaperController(AssociatePdfToPaperInputBoundary associatePdfToPaperUseCaseInteractor) {
        this.associatePdfToPaperUseCaseInteractor = associatePdfToPaperUseCaseInteractor;
    }

    public void execute(String paperUrl, String pdfId) {
        final AssociatePdfToPaperInputData inputData = new AssociatePdfToPaperInputData(paperUrl, pdfId);
        associatePdfToPaperUseCaseInteractor.execute(inputData);
    }

    public boolean willReplacePdf(String paperUrl, String pdfId) {
        return associatePdfToPaperUseCaseInteractor.willReplacePdf(
                new AssociatePdfToPaperInputData(paperUrl, pdfId));
    }
}