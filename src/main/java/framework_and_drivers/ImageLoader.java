package framework_and_drivers;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import javax.imageio.ImageIO;

public final class ImageLoader {
    private static final String DEFAULT_AVATAR_PATH = "/defaultavatar.png";

    /**
     * Returns the default avatar shown when a player has no profile picture.
     *
     * @return the default avatar, or null if the resource file is missing
     */
    public static Image getDefaultAvatar() {
        return loadLocalImage(DEFAULT_AVATAR_PATH);
    }

    /**
     * Loads the image at an online URL.
     * Falls back to the default avatar if the URL is empty or invalid, the
     * download fails, or the file isn't an image.
     *
     * @param imageUrl the web address of the image
     * @return the downloaded image, or the default avatar if it couldn't be loaded
     */
    public static Image loadRemoteImage(String imageUrl) {
        try {
            URL url = URI.create(imageUrl).toURL();
            BufferedImage image = ImageIO.read(url);
            if (image == null) {
                System.err.println("Missing image: " + imageUrl);
                return getDefaultAvatar();
            }
            return image;
        } catch (Exception e) {
            return getDefaultAvatar();
        }
    }

    /**
     * Loads an image bundled with the app.
     *
     * @param resourcePath path of the image inside the resources folder
     * @return the image, or null if the file is missing or can't be read
     */
    public static Image loadLocalImage(String resourcePath) {
        URL imageUrl = ImageLoader.class.getResource(resourcePath);
        if (imageUrl == null) {
            System.err.println("Missing image: " + resourcePath);
            return null;
        }

        try {
            return ImageIO.read(imageUrl);
        } catch (IOException e) {
            return null;
        }
    }
}