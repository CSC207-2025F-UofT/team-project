package entity;

import java.time.LocalDate;

/**
 * A photo of a celestial object shared by a user.
 */
public class Post {
    private final String title;
    private final String username;
    private final String celestialObject;
    private final LocalDate dateTaken;
    private final String imagePath;

    /**
     * Creates a Post with given title, username, celestial object, date taken, and image path.
     * @param title The title of the photo.
     * @param username The username of the user who posted the photo.
     * @param celestialObject The name of the celestial object shown in the photo.
     * @param dateTaken The date the photo was taken.
     * @param imagePath The path of the image file.
     */
    public Post(String title, String username, String celestialObject,
                LocalDate dateTaken, String imagePath) {
        this.title = title;
        this.username = username;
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
     * Gets the username of the user who posted the photo.
     * @return The username of the user who posted the photo.
     */
    public String getUsername() {
        return this.username;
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
     * @return The date the photo was taken.
     */
    public LocalDate getDateTaken() {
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
