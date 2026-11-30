package use_case.delete_pdf;

/**
 * OUTPUT BOUNDARY: how use case 4.4 reports its result.
 */
public interface DeletePdfOutputBoundary {

    /** Step 6: the PDF is gone; the paper (if any) stays in the library. */
    void prepareSuccessView(DeletePdfOutputData outputData);

    /** The PDF was not found or belongs to someone else. */
    void prepareFailView(String errorMessage);
}
