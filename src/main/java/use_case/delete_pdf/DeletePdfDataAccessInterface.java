package use_case.delete_pdf;

import entity.PdfLibrary;

public interface DeletePdfDataAccessInterface {
    PdfLibrary loadPdfLibrary(String userId);

    void savePdfLibrary(String userId, PdfLibrary library);

    void deleteFile(String pdfId);
}
