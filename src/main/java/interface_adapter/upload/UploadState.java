package interface_adapter.upload;

import java.time.LocalDate;

/**
 * The state for the Upload View Model.
 */
public class UploadState {
    private String imagePath = "";
    private String title = "";
    private String celestialObject = "";
    private String dateTaken = LocalDate.now().toString();
    private String error;
    private String successMessage;

    /**
     * Gets the path of the image file the user selected.
     * @return The path of the selected image file, or an empty string if none is selected.
     */
    public String getImagePath() {
        return this.imagePath;
    }

    /**
     * Sets the path of the image file the user selected.
     * @param imagePath The path of the selected image file.
     */
    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    /**
     * Gets the title entered by the user.
     * @return The title of the photo.
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * Sets the title entered by the user.
     * @param title The title of the photo.
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Gets the celestial object entered by the user.
     * @return The name of the celestial object shown in the photo.
     */
    public String getCelestialObject() {
        return this.celestialObject;
    }

    /**
     * Sets the celestial object entered by the user.
     * @param celestialObject The name of the celestial object shown in the photo.
     */
    public void setCelestialObject(String celestialObject) {
        this.celestialObject = celestialObject;
    }

    /**
     * Gets the date taken entered by the user. Defaults to today's date.
     * @return The date the photo was taken, in the format YYYY-MM-DD.
     */
    public String getDateTaken() {
        return this.dateTaken;
    }

    /**
     * Sets the date taken entered by the user.
     * @param dateTaken The date the photo was taken, in the format YYYY-MM-DD.
     */
    public void setDateTaken(String dateTaken) {
        this.dateTaken = dateTaken;
    }

    /**
     * Gets the error message to show to the user.
     * @return The error message, or null if there is no error.
     */
    public String getError() {
        return this.error;
    }

    /**
     * Sets the error message to show to the user.
     * @param error The error message, or null to clear it.
     */
    public void setError(String error) {
        this.error = error;
    }

    /**
     * Gets the message to show after a successful upload.
     * @return The success message, or null if there is none.
     */
    public String getSuccessMessage() {
        return this.successMessage;
    }

    /**
     * Sets the message to show after a successful upload.
     * @param successMessage The success message, or null to clear it.
     */
    public void setSuccessMessage(String successMessage) {
        this.successMessage = successMessage;
    }
}
