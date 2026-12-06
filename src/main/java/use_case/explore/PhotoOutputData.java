package use_case.explore;

/**
 * The details of one shared photo, as passed from the Explore Use Case to the presenter.
 */
public class PhotoOutputData {
    private final String title;
    private final String celestialObject;
    private final String dateTaken;
    private final String imagePath;

    /**
     * Creates a PhotoOutputData with given title, celestial object, date taken, and image path.
     * @param title The title of the photo.
     * @param celestialObject The name of the celestial object shown in the photo.
     * @param dateTaken The date the photo was taken, in the format YYYY-MM-DD.
     * @param imagePath The path of the image file.
     */
    public PhotoOutputData(String title, String celestialObject, String dateTaken, String imagePath) {
        this.title = title;
        this.celestialObject = celestialObject;
        this.dateTaken = dateTaken;
        this.imagePath = imagePath;
    }

    /**
     * Gets the title of the photo.
     * @return The title of the photo.
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * Gets the name of the celestial object shown in the photo.
     * @return The name of the celestial object shown in the photo.
     */
    public String getCelestialObject() {
        return this.celestialObject;
    }

    /**
     * Gets the date the photo was taken.
     * @return The date the photo was taken, in the format YYYY-MM-DD.
     */
    public String getDateTaken() {
        return this.dateTaken;
    }

    /**
     * Gets the path of the image file.
     * @return The path of the image file.
     */
    public String getImagePath() {
        return this.imagePath;
    }
}
