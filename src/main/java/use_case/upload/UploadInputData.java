package use_case.upload;

/**
 * The Input Data for the Upload Use Case.
 */
public class UploadInputData {
    private final String username;
    private final String imagePath;
    private final String title;
    private final String celestialObject;
    private final String dateTaken;

    /**
     * Creates an UploadInputData with given username, image path, title, celestial object, and date taken.
     * @param username The username of the logged-in user.
     * @param imagePath The path of the image file the user selected.
     * @param title The title of the photo.
     * @param celestialObject The name of the celestial object shown in the photo.
     * @param dateTaken The date the photo was taken, in the format YYYY-MM-DD.
     */
    public UploadInputData(String username, String imagePath, String title,
                           String celestialObject, String dateTaken) {
        this.username = username;
        this.imagePath = imagePath;
        this.title = title;
        this.celestialObject = celestialObject;
        this.dateTaken = dateTaken;
    }

    /**
     * Gets the username of the logged-in user.
     * @return The username of the logged-in user.
     */
    String getUsername() {
        return this.username;
    }

    /**
     * Gets the path of the image file the user selected.
     * @return The path of the image file the user selected.
     */
    String getImagePath() {
        return this.imagePath;
    }

    /**
     * Gets the title of the photo.
     * @return The title of the photo.
     */
    String getTitle() {
        return this.title;
    }

    /**
     * Gets the name of the celestial object shown in the photo.
     * @return The name of the celestial object shown in the photo.
     */
    String getCelestialObject() {
        return this.celestialObject;
    }

    /**
     * Gets the date the photo was taken, as entered by the user.
     * @return The date the photo was taken, in the format YYYY-MM-DD.
     */
    String getDateTaken() {
        return this.dateTaken;
    }
}
