package use_case.associate_pdf_to_paper;

public interface AssociatePdfToPaperInputBoundary {
    void execute(AssociatePdfToPaperInputData inputData);

    boolean willReplacePdf(AssociatePdfToPaperInputData inputData);
}