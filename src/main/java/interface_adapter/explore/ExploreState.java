package interface_adapter.explore;

import java.util.ArrayList;
import java.util.List;

/**
 * The state for the Explore View Model: the photos to show, grouped by user,
 * or a message when there is nothing to show.
 */
public class ExploreState {
    private List<UserSection> sections = new ArrayList<>();
    private String message;

    /**
     * Gets the sections to show, one per user.
     * @return The sections, in display order.
     */
    public List<UserSection> getSections() {
        return this.sections;
    }

    /**
     * Sets the sections to show, one per user.
     * @param sections The sections, in display order.
     */
    public void setSections(List<UserSection> sections) {
        this.sections = sections;
    }

    /**
     * Gets the message to show instead of photos, e.g. when there is nothing to explore.
     * @return The message, or null if photos should be shown.
     */
    public String getMessage() {
        return this.message;
    }

    /**
     * Sets the message to show instead of photos.
     * @param message The message, or null if photos should be shown.
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * One user and the photos they have shared.
     */
    public static class UserSection {
        private final String username;
        private final List<Photo> photos;

        /**
         * Creates a UserSection with given username and photos.
         * @param username The username of the user.
         * @param photos The user's photos, newest first.
         */
        public UserSection(String username, List<Photo> photos) {
            this.username = username;
            this.photos = photos;
        }

        /**
         * Gets the username of the user.
         * @return The username of the user.
         */
        public String getUsername() {
            return this.username;
        }

        /**
         * Gets the user's photos.
         * @return The user's photos, newest first.
         */
        public List<Photo> getPhotos() {
            return this.photos;
        }
    }

    /**
     * The details of one photo, ready to be shown.
     */
    public static class Photo {
        private final String title;
        private final String username;
        private final String celestialObject;
        private final String dateTaken;
        private final String imagePath;

        /**
         * Creates a Photo with given title, username, celestial object, date taken, and image path.
         * @param title The title of the photo.
         * @param username The username of the user who posted the photo.
         * @param celestialObject The name of the celestial object shown in the photo.
         * @param dateTaken The date the photo was taken, in the format YYYY-MM-DD.
         * @param imagePath The path of the image file.
         */
        public Photo(String title, String username, String celestialObject,
                     String dateTaken, String imagePath) {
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
}
