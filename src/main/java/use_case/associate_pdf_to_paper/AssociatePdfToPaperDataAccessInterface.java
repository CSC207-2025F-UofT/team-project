package use_case.associate_pdf_to_paper;

import entity.PaperLibrary;
import entity.PdfLibrary;

public interface AssociatePdfToPaperDataAccessInterface {
    PaperLibrary loadLibrary(String userId);

    PdfLibrary loadPdfLibrary(String userId);

    void savePdfLibrary(String userId, PdfLibrary library);
}