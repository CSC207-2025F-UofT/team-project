package uses.browse;

import entity.Product;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BrowseInteractorTest {
    @Test
    void firstAndNextRequestsCallMatchingDataAccessMethods() {
        RecordingDataAccess dataAccess = new RecordingDataAccess();
        RecordingOutput output = new RecordingOutput();
        BrowseInteractor interactor = new BrowseInteractor(dataAccess, output);

        interactor.execute(new BrowseInputData(7, true));
        assertEquals(1, dataAccess.firstCalls);
        assertEquals(7, dataAccess.requestedBlockSize);
        assertEquals(0, dataAccess.nextCalls);

        interactor.execute(new BrowseInputData(7, false));
        assertEquals(1, dataAccess.nextCalls);
        assertEquals(2, output.successCalls);
    }

    @Test
    void hasMoreComesFromTheDataAccessBlockEvenWhenItIsShort() {
        RecordingDataAccess dataAccess = new RecordingDataAccess();
        dataAccess.block = new ProductBlock(
                Collections.singletonList(Product.builder().id("one").build()), true);
        RecordingOutput output = new RecordingOutput();

        new BrowseInteractor(dataAccess, output).execute(new BrowseInputData(20, true));

        assertTrue(output.data.hasMore());
        assertEquals(1, output.data.getItems().size());
    }

    @Test
    void emptyBlockIsSuccessful() {
        RecordingDataAccess dataAccess = new RecordingDataAccess();
        dataAccess.block = new ProductBlock(Collections.emptyList(), false);
        RecordingOutput output = new RecordingOutput();

        new BrowseInteractor(dataAccess, output).execute(new BrowseInputData(20, true));

        assertEquals(1, output.successCalls);
        assertEquals(0, output.data.getItems().size());
        assertFalse(output.data.hasMore());
        assertNull(output.error);
    }

    @Test
    void dataAccessFailurePreparesFriendlyFailureView() {
        RecordingDataAccess dataAccess = new RecordingDataAccess();
        dataAccess.failure = new IllegalStateException("private backend detail");
        RecordingOutput output = new RecordingOutput();

        new BrowseInteractor(dataAccess, output).execute(new BrowseInputData(20, true));

        assertEquals(0, output.successCalls);
        assertEquals(1, output.failureCalls);
        assertTrue(output.error.contains("Please try again"));
        assertFalse(output.error.contains("private backend detail"));
    }

    @Test
    void mapsImageFallbacksTitlesAndSkipsNullProducts() {
        Product mainImageProduct = Product.builder()
                .id("main")
                .title("Main image")
                .images(Arrays.asList(
                        Product.Image.builder().url("first").isMainImage(false).build(),
                        Product.Image.builder().url("original").cleanedUrl("cleaned")
                                .isMainImage(true).build()))
                .build();
        Product firstImageProduct = Product.builder()
                .id("first")
                .images(Arrays.asList(
                        Product.Image.builder().url("first-url").build(),
                        Product.Image.builder().url("second-url").isMainImage(false).build()))
                .build();
        Product urlFallbackProduct = Product.builder()
                .id("url")
                .images(Collections.singletonList(Product.Image.builder()
                        .url("fallback-url").cleanedUrl(null).build()))
                .build();
        Product nullImagesProduct = Product.builder().id("null-images").images(null).build();
        Product emptyImagesProduct = Product.builder().id("empty-images")
                .images(Collections.emptyList()).build();

        RecordingDataAccess dataAccess = new RecordingDataAccess();
        dataAccess.block = new ProductBlock(Arrays.asList(
                mainImageProduct, firstImageProduct, urlFallbackProduct,
                nullImagesProduct, emptyImagesProduct, null), false);
        RecordingOutput output = new RecordingOutput();

        new BrowseInteractor(dataAccess, output).execute(new BrowseInputData(20, true));

        List<ProductSummary> items = output.data.getItems();
        assertEquals(5, items.size());
        assertEquals("cleaned", items.get(0).getImageUrl());
        assertEquals(Arrays.asList("cleaned", "original", "first"),
                items.get(0).getImageUrls());
        assertEquals("first-url", items.get(1).getImageUrl());
        assertEquals(Arrays.asList("first-url", "second-url"), items.get(1).getImageUrls());
        assertEquals("fallback-url", items.get(2).getImageUrl());
        assertEquals("", items.get(3).getImageUrl());
        assertEquals("", items.get(4).getImageUrl());
        assertEquals("", items.get(1).getTitle());
    }

    @Test
    void mainWebpUrlIsPreferredOverOtherMainImageVariants() {
        Product webpMainImage = Product.builder()
                .id("webp")
                .images(Collections.singletonList(Product.Image.builder()
                        .url("https://images.example/main.webp?size=large")
                        .cleanedUrl("https://images.example/main.jpg")
                        .isMainImage(true)
                        .build()))
                .build();
        RecordingDataAccess dataAccess = new RecordingDataAccess();
        dataAccess.block = new ProductBlock(Collections.singletonList(webpMainImage), false);
        RecordingOutput output = new RecordingOutput();

        new BrowseInteractor(dataAccess, output).execute(new BrowseInputData(20, true));

        assertEquals("https://images.example/main.webp?size=large",
                output.data.getItems().get(0).getImageUrl());
    }

    @Test
    void firstRequestPassesParsedFiltersToDataAccess() {
        RecordingDataAccess dataAccess = new RecordingDataAccess();

        new BrowseInteractor(dataAccess, new RecordingOutput()).execute(
                new BrowseInputData(20, true, "Hoodies", "female", " 10 ", ""));

        assertEquals("Hoodies", dataAccess.filters.getCategory());
        assertEquals("female", dataAccess.filters.getGender());
        assertEquals(10.0, dataAccess.filters.getMinPrice());
        assertNull(dataAccess.filters.getMaxPrice());
    }

    @Test
    void invalidPricesFailWithoutQuerying() {
        RecordingDataAccess dataAccess = new RecordingDataAccess();
        RecordingOutput output = new RecordingOutput();
        BrowseInteractor interactor = new BrowseInteractor(dataAccess, output);

        interactor.execute(new BrowseInputData(20, true, "", "", "50", "10"));
        interactor.execute(new BrowseInputData(20, true, "", "", "-1", ""));
        interactor.execute(new BrowseInputData(20, true, "", "", "", "abc"));
        interactor.execute(new BrowseInputData(20, true, "", "", "NaN", ""));

        assertEquals(0, dataAccess.firstCalls);
        assertEquals(4, output.failureCalls);
    }

    private static final class RecordingDataAccess implements BrowseDataAccessInterface {
        private int firstCalls;
        private int nextCalls;
        private int requestedBlockSize;
        private BrowseFilters filters;
        private ProductBlock block = new ProductBlock(Collections.emptyList(), false);
        private RuntimeException failure;

        @Override
        public ProductBlock loadFirstBlock(int blockSize, BrowseFilters filters) {
            this.filters = filters;
            firstCalls++;
            requestedBlockSize = blockSize;
            if (failure != null) {
                throw failure;
            }
            return block;
        }

        @Override
        public ProductBlock loadNextBlock() {
            nextCalls++;
            if (failure != null) {
                throw failure;
            }
            return block;
        }
    }

    private static final class RecordingOutput implements BrowseOutputBoundary {
        private int successCalls;
        private int failureCalls;
        private BrowseOutputData data;
        private String error;

        @Override
        public void prepareSuccessView(BrowseOutputData data) {
            successCalls++;
            this.data = data;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failureCalls++;
            error = errorMessage;
        }
    }
}
