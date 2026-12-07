package adapters.browse;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What the browse page shows for one product: its title, images and price, already formatted for
 * display.
 */
public final class ProductCard {
    private final String id;
    private final String title;
    private final String imageUrl;
    private final List<String> imageUrls;

    public ProductCard(String id, String title, String imageUrl) {
        this(id, title, imageUrl, singleImageUrl(imageUrl));
    }

    public ProductCard(String id, String title, String imageUrl, List<String> imageUrls) {
        this.id = id;
        this.title = title;
        this.imageUrl = imageUrl;
        this.imageUrls = immutableImageUrls(imageUrls);
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    private static List<String> singleImageUrl(String imageUrl) {
        return imageUrl == null || imageUrl.trim().isEmpty()
                ? Collections.emptyList()
                : Collections.singletonList(imageUrl);
    }

    private static List<String> immutableImageUrls(List<String> imageUrls) {
        List<String> result = new ArrayList<>();
        if (imageUrls != null) {
            for (String imageUrl : imageUrls) {
                if (imageUrl != null && !imageUrl.trim().isEmpty()) {
                    result.add(imageUrl);
                }
            }
        }
        return Collections.unmodifiableList(result);
    }
}
