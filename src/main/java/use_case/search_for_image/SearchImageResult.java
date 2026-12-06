package use_case.search_for_image;

import java.awt.image.BufferedImage;

public class SearchImageResult {

    private final String photoId;
    private final String photographerName;
    private final String photographerProfileUrl;
    private final BufferedImage previewImage;

    public SearchImageResult(String photoId,
                             String photographerName, String photographerProfileUrl,
                             BufferedImage previewImage) {

        this.photoId = photoId;
        this.photographerName = photographerName;
        this.photographerProfileUrl = photographerProfileUrl;
        this.previewImage = previewImage;
    }

    public String getPhotoId() {
        return this.photoId;
    }

    public String getPhotographerName() {
        return this.photographerName;
    }

    public String getPhotographerProfileUrl() {
        return this.photographerProfileUrl;
    }

    public BufferedImage getPreviewImage() {
        return this.previewImage;
    }
}
