package use_case.search_for_image;

public class SearchImageResult {

    private final String photoId;
    private final String imageUrl;
    private final String downloadLocation;
    private final String photographerName;
    private final String photographerProfileUrl;

    public SearchImageResult(String photoId, String imageUrl, String downloadLocation,
                             String photographerName, String photographerProfileUrl) {

        this.photoId = photoId;
        this.imageUrl = imageUrl;
        this.downloadLocation = downloadLocation;
        this.photographerName = photographerName;
        this.photographerProfileUrl = photographerProfileUrl;
    }

    public String getPhotoId() {
        return this.photoId;
    }

    public String getImageUrl() {
        return this.imageUrl;
    }

    public String getDownloadLocation() {
        return this.downloadLocation;
    }

    public String getPhotographerName() {
        return this.photographerName;
    }

    public String getPhotographerProfileUrl() {
        return this.photographerProfileUrl;
    }
}
