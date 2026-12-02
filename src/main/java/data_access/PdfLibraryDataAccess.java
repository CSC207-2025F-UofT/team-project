package data_access;

import use_case.associate_pdf_to_paper.AssociatePdfToPaperDataAccessInterface;
import use_case.delete_pdf.DeletePdfDataAccessInterface;
import use_case.open_pdf.OpenPdfDataAccessInterface;
import use_case.upload_pdf.UploadPdfDataAccessInterface;

/**
 * Everything the PDF Management use cases need from storage, in one type.
 * Implemented by InMemoryPdfLibraryDataAccess (for tests and demos) and
 * FilePdfLibraryDataAccess (keeps PDFs after the app closes).
 */
public interface PdfLibraryDataAccess extends UploadPdfDataAccessInterface,
        AssociatePdfToPaperDataAccessInterface, OpenPdfDataAccessInterface, DeletePdfDataAccessInterface {
}