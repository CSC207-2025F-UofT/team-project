package use_case.search_for_image;

import java.awt.image.BufferedImage;
import java.util.List;

public interface SearchForImageDataAccessInterface {

    List<SearchImageResult> searchForImages(String query);

    String[] getPhotoDetails(String photoId);

    void trackDownload(String downloadLocation);

    BufferedImage downloadImage(String imageUrl);

}
