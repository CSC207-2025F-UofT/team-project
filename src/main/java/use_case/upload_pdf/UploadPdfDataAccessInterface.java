package use_case.upload_pdf;

import entity.PdfLibrary;

import java.io.IOException;

public interface UploadPdfDataAccessInterface {
    PdfLibrary loadPdfLibrary(String userId);

    void savePdfLibrary(String userId, PdfLibrary library);

    void storeFile(String pdfId, String sourcePath) throws IOException;

    /** Removes a stored copy, so a failed upload leaves no file behind. */
    void deleteFile(String pdfId);
}