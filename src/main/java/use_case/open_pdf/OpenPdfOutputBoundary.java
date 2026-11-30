package use_case.open_pdf;

public interface OpenPdfOutputBoundary {
    void prepareSuccessView(OpenPdfOutputData outputData);

    void prepareFailView(String errorMessage);
}