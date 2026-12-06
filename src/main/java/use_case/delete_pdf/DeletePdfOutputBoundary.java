package use_case.delete_pdf;

public interface DeletePdfOutputBoundary {
    void prepareSuccessView();

    void prepareFailView(String errorMessage);
}