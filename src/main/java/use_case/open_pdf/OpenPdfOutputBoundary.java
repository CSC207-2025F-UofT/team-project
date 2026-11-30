package use_case.open_pdf;

/**
 * OUTPUT BOUNDARY: how use case 4.3 reports its result.
 */
public interface OpenPdfOutputBoundary {

    /** Step 4: here is the file to open. */
    void prepareSuccessView(OpenPdfOutputData outputData);

    /** PDF not found, not the user's, or the file can't be loaded (4a). */
    void prepareFailView(String errorMessage);
}
