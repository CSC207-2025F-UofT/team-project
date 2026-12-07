package uses.browse;

import entity.Product;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Turns a {@link Product} into the {@link ProductSummary} that product screens show: its title
 * and image URLs, main image first and WebP URLs preferred. Shared by browsing and by viewing
 * an outfit's products, so both show products the same way.
 */
public final class ProductSummaryMapper {
    private ProductSummaryMapper() {
    }

    /**
     * Summarises a product for display.
     *
     * @param product the product; must not be null
     * @return the summary
     */
    public static ProductSummary toSummary(Product product) {
        String title = product.getTitle() == null ? "" : product.getTitle();
        List<String> imageUrls = imageUrls(product.getImages());
        String imageUrl = imageUrls.isEmpty() ? "" : imageUrls.get(0);
        return new ProductSummary(product.getId(), title, imageUrl, imageUrls);
    }

    private static List<String> imageUrls(List<Product.Image> images) {
        if (images == null || images.isEmpty()) {
            return Collections.emptyList();
        }

        Product.Image chosen = null;
        for (Product.Image image : images) {
            if (image != null && Boolean.TRUE.equals(image.getIsMainImage())) {
                chosen = image;
                break;
            }
        }
        if (chosen == null) {
            for (Product.Image image : images) {
                if (image != null) {
                    chosen = image;
                    break;
                }
            }
        }

        Set<String> candidates = new LinkedHashSet<>();
        addImageUrls(candidates, chosen);
        for (Product.Image image : images) {
            if (image != chosen) {
                addImageUrls(candidates, image);
            }
        }
        return new ArrayList<>(candidates);
    }

    private static void addImageUrls(Set<String> candidates, Product.Image image) {
        if (image == null) {
            return;
        }
        String cleanedUrl = image.getCleanedUrl();
        String url = image.getUrl();
        if (isWebpUrl(cleanedUrl)) {
            addUrl(candidates, cleanedUrl);
        }
        if (isWebpUrl(url)) {
            addUrl(candidates, url);
        }
        addUrl(candidates, cleanedUrl);
        addUrl(candidates, url);
    }

    private static boolean isWebpUrl(String url) {
        if (url == null) {
            return false;
        }
        int queryIndex = url.indexOf('?');
        int fragmentIndex = url.indexOf('#');
        int suffixIndex = url.length();
        if (queryIndex >= 0) {
            suffixIndex = Math.min(suffixIndex, queryIndex);
        }
        if (fragmentIndex >= 0) {
            suffixIndex = Math.min(suffixIndex, fragmentIndex);
        }
        return url.substring(0, suffixIndex).toLowerCase(Locale.ROOT).endsWith(".webp");
    }

    private static void addUrl(Set<String> candidates, String url) {
        if (url != null && !url.trim().isEmpty()) {
            candidates.add(url.trim());
        }
    }
}
