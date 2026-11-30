package use_case.delete_pdf;

import entity.Paper;
import entity.PdfFile;

/**
 * DATA ACCESS INTERFACE: the storage methods use case 4.4 needs.
 */
public interface DeletePdfDataAccessInterface {

    /** Returns the PDF with this ID, or null if there is none. */
    PdfFile getPdf(String pdfId);

    /** Returns the paper this PDF is attached to, or null if it isn't attached. */
    Paper findPaperByPdfId(String pdfId);

    /** Saves the paper after its PDF link was removed. */
    void savePaper(Paper paper);

    /** Removes the PDF's information and its stored file. */
    void deletePdf(String pdfId);
}
