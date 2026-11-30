package use_case.upload;

/**
 * Input Boundary for uploading a photo.
 */
public interface UploadInputBoundary {
    /**
     * Executes the Upload Use Case.
     * @param uploadInputData The input data.
     */
    void execute(UploadInputData uploadInputData);
}
