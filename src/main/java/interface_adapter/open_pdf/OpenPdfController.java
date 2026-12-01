package interface_adapter.open_pdf;

import use_case.open_pdf.OpenPdfInputBoundary;
import use_case.open_pdf.OpenPdfInputData;

public class OpenPdfController {
    private final OpenPdfInputBoundary openPdfUseCaseInteractor;

    public OpenPdfController(OpenPdfInputBoundary openPdfUseCaseInteractor) {
        this.openPdfUseCaseInteractor = openPdfUseCaseInteractor;
    }

    public void execute(String pdfId) {
        final OpenPdfInputData inputData = new OpenPdfInputData(pdfId);
        openPdfUseCaseInteractor.execute(inputData);
    }
}