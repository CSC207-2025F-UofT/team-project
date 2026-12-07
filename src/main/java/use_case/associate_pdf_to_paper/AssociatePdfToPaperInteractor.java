package use_case.associate_pdf_to_paper;

import entity.PdfLibrary;

public class AssociatePdfToPaperInteractor implements AssociatePdfToPaperInputBoundary {
    private final AssociatePdfToPaperDataAccessInterface dataAccess;
    private final AssociatePdfToPaperOutputBoundary outputBoundary;
    private final String userId;

    public AssociatePdfToPaperInteractor(AssociatePdfToPaperDataAccessInterface dataAccess,
                                         AssociatePdfToPaperOutputBoundary outputBoundary,
                                         String userId) {
        this.dataAccess = dataAccess;
        this.outputBoundary = outputBoundary;
        this.userId = userId;
    }

    @Override
    public void execute(AssociatePdfToPaperInputData inputData) {
        String paperUrl = inputData.getPaperUrl();
        String pdfId = inputData.getPdfId();
        if (paperUrl == null || paperUrl.isBlank()) {
            outputBoundary.prepareFailView("Select a paper to attach the PDF to.");
            return;
        }
        if (pdfId == null || pdfId.isBlank()) {
            outputBoundary.prepareFailView("Select a PDF to attach.");
            return;
        }
        if (!dataAccess.loadLibrary(userId).containsPaper(paperUrl)) {
            outputBoundary.prepareFailView("This paper is not in your library.");
            return;
        }

        PdfLibrary library = dataAccess.loadPdfLibrary(userId);
        boolean attached = library.attachToPaper(paperUrl, pdfId);
        if (attached) {
            dataAccess.savePdfLibrary(userId, library);
            outputBoundary.prepareSuccessView();
        } else {
            outputBoundary.prepareFailView("This PDF is not in your library.");
        }
    }

    @Override
    public boolean willReplacePdf(AssociatePdfToPaperInputData inputData) {
        String currentPdfId = dataAccess.loadPdfLibrary(userId).getPdfIdForPaper(inputData.getPaperUrl());
        return currentPdfId != null && !currentPdfId.equals(inputData.getPdfId());
    }
}