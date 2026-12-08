package use_case.associate_pdf_to_paper;

public interface AssociatePdfToPaperOutputBoundary {
    void prepareSuccessView();

    void prepareFailView(String errorMessage);
}