package use_case.delete_pdf;

import entity.PdfLibrary;

public class DeletePdfInteractor implements DeletePdfInputBoundary {
    private final DeletePdfDataAccessInterface dataAccess;
    private final DeletePdfOutputBoundary outputBoundary;
    private final String userId;

    public DeletePdfInteractor(DeletePdfDataAccessInterface dataAccess,
                               DeletePdfOutputBoundary outputBoundary,
                               String userId) {
        this.dataAccess = dataAccess;
        this.outputBoundary = outputBoundary;
        this.userId = userId;
    }

    @Override
    public void execute(DeletePdfInputData inputData) {
        String pdfId = inputData.getPdfId();
        if (pdfId == null || pdfId.isBlank()) {
            outputBoundary.prepareFailView("Select a PDF to delete.");
            return;
        }

        // Removing the PDF also detaches it from its paper; the paper stays saved.
        PdfLibrary library = dataAccess.loadPdfLibrary(userId);
        boolean removed = library.removePdf(pdfId);
        if (removed) {
            dataAccess.savePdfLibrary(userId, library);
            dataAccess.deleteFile(pdfId);
            outputBoundary.prepareSuccessView();
        } else {
            outputBoundary.prepareFailView("This PDF is not in your library.");
        }
    }

    @Override
    public boolean canDelete(DeletePdfInputData inputData) {
        String pdfId = inputData.getPdfId();
        return pdfId != null && !pdfId.isBlank() && dataAccess.loadPdfLibrary(userId).containsPdf(pdfId);
    }
}