package interface_adapter.delete_pdf;

import use_case.delete_pdf.DeletePdfInputBoundary;
import use_case.delete_pdf.DeletePdfInputData;

public class DeletePdfController {
    private final DeletePdfInputBoundary deletePdfUseCaseInteractor;

    public DeletePdfController(DeletePdfInputBoundary deletePdfUseCaseInteractor) {
        this.deletePdfUseCaseInteractor = deletePdfUseCaseInteractor;
    }

    public void execute(String pdfId) {
        final DeletePdfInputData inputData = new DeletePdfInputData(pdfId);
        deletePdfUseCaseInteractor.execute(inputData);
    }

    public boolean canDelete(String pdfId) {
        return deletePdfUseCaseInteractor.canDelete(new DeletePdfInputData(pdfId));
    }
}