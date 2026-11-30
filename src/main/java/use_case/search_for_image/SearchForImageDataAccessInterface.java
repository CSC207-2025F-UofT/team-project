package use_case.search_for_image;

import java.util.List;

public interface SearchForImageDataAccessInterface {

    List<SearchImageResult> searchForImages(String query);
}
