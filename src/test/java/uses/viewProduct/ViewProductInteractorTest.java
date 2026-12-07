package uses.viewProduct;

import entity.Product;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ViewProductInteractorTest {
    private final RecordingOutput output = new RecordingOutput();

    @Test
    void foundProductShowsItsDetails() {
        Product product = Product.builder()
                .id("p1")
                .title("  Linen Shirt  ")
                .description("Light and airy.")
                .brands(Arrays.asList(null, brand(" "), brand("Acme"), brand("Other")))
                .category(Product.Category.builder().title("Shirts").build())
                .materials(Arrays.asList("Linen", " ", "Linen", null, "Cotton"))
                .keyFeatures(Collections.singletonList("Relaxed fit"))
                .images(Collections.singletonList(Product.Image.builder()
                        .url("https://img/p1.jpg").isMainImage(true).build()))
                .offers(Collections.singletonList(offer("shop.com", 40.0, 55.0, "USD")))
                .build();
        RecordingDataAccess dataAccess = new RecordingDataAccess(Optional.of(product));

        new ViewProductInteractor(dataAccess, output).execute(new ViewProductInputData(" p1 "));

        assertEquals(Collections.singletonList("p1"), dataAccess.requestedIds);
        ViewProductOutputData data = output.data;
        assertEquals("p1", data.getProductId());
        assertEquals("Linen Shirt", data.getTitle());
        assertEquals("Light and airy.", data.getDescription());
        assertEquals("Acme", data.getBrand());
        assertEquals("Shirts", data.getCategory());
        assertEquals(Arrays.asList("Linen", "Cotton"), data.getMaterials());
        assertEquals(Collections.singletonList("Relaxed fit"), data.getKeyFeatures());
        assertEquals(Collections.singletonList("https://img/p1.jpg"), data.getImageUrls());
        assertEquals(40.0, data.getPrice().getAsDouble());
        assertEquals(55.0, data.getCompareAtPrice().getAsDouble());
        assertEquals("USD", data.getCurrency());
        assertEquals("shop.com", data.getRetailer());
        assertEquals("https://shop.com/p1", data.getProductUrl());
        assertEquals("in_stock", data.getAvailability());
        assertNull(output.error);
    }

    @Test
    void cheapestPricedOfferIsShown() {
        Product product = Product.builder().id("p1").offers(Arrays.asList(
                offer("unpriced.com", null, null, "USD"),
                offer("pricey.com", 90.0, null, "USD"),
                null,
                offer("cheap.com", 30.0, null, "USD"),
                offer("free.com", 0.0, null, "USD"))).build();

        new ViewProductInteractor(new RecordingDataAccess(Optional.of(product)), output)
                .execute(new ViewProductInputData("p1"));

        assertEquals("cheap.com", output.data.getRetailer());
        assertEquals(30.0, output.data.getPrice().getAsDouble());
    }

    @Test
    void offersWithoutPricesFallBackToTheFirstOffer() {
        Product product = Product.builder().id("p1").offers(Arrays.asList(
                offer("first.com", null, null, null),
                offer("second.com", null, null, null))).build();

        new ViewProductInteractor(new RecordingDataAccess(Optional.of(product)), output)
                .execute(new ViewProductInputData("p1"));

        assertEquals("first.com", output.data.getRetailer());
        assertFalse(output.data.getPrice().isPresent());
    }

    @Test
    void colorsAreValidHexesFromMostToLeastProminent() {
        Product product = Product.builder().id("p1").colors(Arrays.asList(
                color("#00ff00", 0.2),
                color("FF0000", 0.7),
                color("not-a-color", 0.9),
                color("0000FF", null),
                color("#FF0000", 0.1))).build();

        new ViewProductInteractor(new RecordingDataAccess(Optional.of(product)), output)
                .execute(new ViewProductInputData("p1"));

        assertEquals(Arrays.asList("FF0000", "00FF00", "0000FF"), output.data.getColorHexes());
    }

    @Test
    void productWithOnlyAnIdShowsEmptyDetails() {
        Product product = Product.builder().id("p1").build();

        new ViewProductInteractor(new RecordingDataAccess(Optional.of(product)), output)
                .execute(new ViewProductInputData("p1"));

        ViewProductOutputData data = output.data;
        assertEquals("", data.getTitle());
        assertEquals("", data.getBrand());
        assertEquals("", data.getRetailer());
        assertFalse(data.getPrice().isPresent());
        assertTrue(data.getMaterials().isEmpty());
        assertTrue(data.getColorHexes().isEmpty());
        assertTrue(data.getImageUrls().isEmpty());
    }

    @Test
    void missingProductPreparesNotFoundView() {
        new ViewProductInteractor(new RecordingDataAccess(Optional.empty()), output)
                .execute(new ViewProductInputData("gone"));

        assertEquals(ViewProductInteractor.PRODUCT_NOT_FOUND, output.error);
        assertNull(output.data);
    }

    @Test
    void blankIdPreparesNotFoundViewWithoutLookingItUp() {
        RecordingDataAccess dataAccess = new RecordingDataAccess(Optional.empty());

        new ViewProductInteractor(dataAccess, output).execute(new ViewProductInputData("  "));
        new ViewProductInteractor(dataAccess, output).execute(new ViewProductInputData(null));

        assertEquals(ViewProductInteractor.PRODUCT_NOT_FOUND, output.error);
        assertTrue(dataAccess.requestedIds.isEmpty());
    }

    @Test
    void dataAccessFailurePreparesFriendlyFailureView() {
        ViewProductDataAccessInterface failing = productId -> {
            throw new IllegalStateException("statusCode 401");
        };

        new ViewProductInteractor(failing, output).execute(new ViewProductInputData("p1"));

        assertEquals(ViewProductInteractor.LOAD_FAILED, output.error);
        assertNull(output.data);
    }

    @Test
    void outputListsCannotBeChanged() {
        Product product = Product.builder().id("p1")
                .materials(new ArrayList<>(Collections.singletonList("Wool"))).build();

        new ViewProductInteractor(new RecordingDataAccess(Optional.of(product)), output)
                .execute(new ViewProductInputData("p1"));

        List<String> materials = output.data.getMaterials();
        org.junit.jupiter.api.Assertions.assertThrows(
                UnsupportedOperationException.class, () -> materials.add("Silk"));
    }

    private static Product.Brand brand(String name) {
        return Product.Brand.builder().name(name).build();
    }

    private static Product.Offer offer(String domain, Double price, Double compareAt,
                                       String currency) {
        return Product.Offer.builder()
                .domain(domain)
                .url("https://" + domain + "/p1")
                .availability("in_stock")
                .price(Product.Price.builder()
                        .price(price).compareAtPrice(compareAt).currency(currency).build())
                .build();
    }

    private static Product.Color color(String hex, Double percentage) {
        return Product.Color.builder().hex(hex).percentage(percentage).build();
    }

    private static final class RecordingDataAccess implements ViewProductDataAccessInterface {
        private final Optional<Product> result;
        private final List<String> requestedIds = new ArrayList<>();

        private RecordingDataAccess(Optional<Product> result) {
            this.result = result;
        }

        @Override
        public Optional<Product> findProductById(String productId) {
            requestedIds.add(productId);
            return result;
        }
    }

    private static final class RecordingOutput implements ViewProductOutputBoundary {
        private ViewProductOutputData data;
        private String error;

        @Override
        public void prepareSuccessView(ViewProductOutputData outputData) {
            data = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
