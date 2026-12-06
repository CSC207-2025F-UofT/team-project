package use_case.wardrobe;

/** Port that cuts the clothing out of a photo (the Wear House API in production). */
public interface BackgroundRemover {
    /**
     * @param sourceImagePath the photo the user picked
     * @return a PNG with a transparent background, cropped to the clothing
     * @throws IllegalArgumentException if the photo is unusable; the message is shown to the user
     * @throws RuntimeException if background removal is unavailable right now
     */
    byte[] removeBackground(String sourceImagePath);
}
