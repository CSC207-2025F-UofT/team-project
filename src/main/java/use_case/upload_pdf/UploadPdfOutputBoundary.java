package use_case.upload_pdf;

public interface UploadPdfOutputBoundary {
    void prepareSuccessView();

    void prepareFailView(String errorMessage);
}
