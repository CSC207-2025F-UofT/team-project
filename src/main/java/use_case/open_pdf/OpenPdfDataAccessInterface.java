package use_case.open_pdf;

import entity.PdfLibrary;

public interface OpenPdfDataAccessInterface {
    PdfLibrary loadPdfLibrary(String userId);

    String getFilePath(String pdfId);
}
