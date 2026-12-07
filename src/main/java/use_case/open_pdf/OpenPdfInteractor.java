package use_case.open_pdf;

import entity.PdfFile;

public class OpenPdfInteractor implements OpenPdfInputBoundary {
    private final OpenPdfDataAccessInterface dataAccess;
    private final OpenPdfOutputBoundary outputBoundary;
    private final String userId;

    public OpenPdfInteractor(OpenPdfDataAccessInterface dataAccess,
                             OpenPdfOutputBoundary outputBoundary,
                             String userId) {
        this.dataAccess = dataAccess;
        this.outputBoundary = outputBoundary;
        this.userId = userId;
    }

    @Override
    public void execute(OpenPdfInputData inputData) {
        String pdfId = inputData.getPdfId();
        if (pdfId == null || pdfId.isBlank()) {
            outputBoundary.prepareFailView("Select a PDF to open.");
            return;
        }

        PdfFile pdf = dataAccess.loadPdfLibrary(userId).getPdf(pdfId);
        if (pdf == null || !pdf.belongsTo(userId)) {
            outputBoundary.prepareFailView("This PDF is not in your library.");
            return;
        }

        String filePath = dataAccess.getFilePath(pdfId);
        if (filePath == null) {
            outputBoundary.prepareFailView("The file could not be loaded.");
            return;
        }
        outputBoundary.prepareSuccessView(new OpenPdfOutputData(pdf.getFileName(), filePath));
    }
}