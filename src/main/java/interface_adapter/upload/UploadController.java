package interface_adapter.upload;

import use_case.upload.UploadInputBoundary;
import use_case.upload.UploadInputData;

/**
 * Controller for the Upload Use Case.
 */
public class UploadController {

    private final UploadInputBoundary uploadInteractor;

    /**
     * Creates an UploadController with given interactor.
     * @param uploadInteractor The interactor for the Upload Use Case.
     */
    public UploadController(UploadInputBoundary uploadInteractor) {
        this.uploadInteractor = uploadInteractor;
    }

    /**
     * Executes the Upload Use Case.
     * @param username The username of the logged-in user.
     * @param imagePath The path of the image file the user selected.
     * @param title The title of the photo.
     * @param celestialObject The name of the celestial object shown in the photo.
     * @param dateTaken The date the photo was taken, in the format YYYY-MM-DD.
     */
    public void execute(String username, String imagePath, String title,
                        String celestialObject, String dateTaken) {
        final UploadInputData inputData = new UploadInputData(
                username, imagePath, title, celestialObject, dateTaken);
        uploadInteractor.execute(inputData);
    }
}
