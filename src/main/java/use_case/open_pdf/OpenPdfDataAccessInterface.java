package use_case.open_pdf;

import entity.PdfFile;

/**
 * DATA ACCESS INTERFACE: the storage methods use case 4.3 needs.
 */
public interface OpenPdfDataAccessInterface {

    /** Returns the PDF with this ID, or null if there is none. */
    PdfFile getPdf(String pdfId);

    /** Returns where the PDF's file is stored, or null if the file is missing. */
    String getFilePath(String pdfId);
}
