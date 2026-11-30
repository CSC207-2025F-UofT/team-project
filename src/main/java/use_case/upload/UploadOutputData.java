package use_case.upload;

/**
 * Output Data for the Upload Use Case.
 */
public class UploadOutputData {
    private final String title;

    /**
     * Creates an UploadOutputData with given title.
     * @param title The title of the uploaded photo.
     */
    public UploadOutputData(String title) {
        this.title = title;
    }

    /**
     * Gets the title of the uploaded photo.
     * @return The title of the uploaded photo.
     */
    public String getTitle() {
        return this.title;
    }
}
