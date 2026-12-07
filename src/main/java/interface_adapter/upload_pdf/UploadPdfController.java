package interface_adapter.upload_pdf;

import use_case.upload_pdf.UploadPdfInputBoundary;
import use_case.upload_pdf.UploadPdfInputData;

public class UploadPdfController {
    private final UploadPdfInputBoundary uploadPdfUseCaseInteractor;

    public UploadPdfController(UploadPdfInputBoundary uploadPdfUseCaseInteractor) {
        this.uploadPdfUseCaseInteractor = uploadPdfUseCaseInteractor;
    }

    public void execute(String fileName, long sizeBytes, String sourcePath) {
        final UploadPdfInputData inputData = new UploadPdfInputData(fileName, sizeBytes, sourcePath);
        uploadPdfUseCaseInteractor.execute(inputData);
    }
}