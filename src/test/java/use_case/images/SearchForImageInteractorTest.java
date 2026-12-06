package use_case.images;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.search_for_image.*;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SearchForImageInteractorTest {

    private static class OutputRecorder implements SearchForImageOutputBoundary {
        SearchForImageOutputData success;
        String failure;

        @Override
        public void prepareSuccessView(SearchForImageOutputData data) {
            success = data;
        }

        @Override
        public void prepareFailView(String error) {
            failure = error;
        }
    }

    @Test
    void successTest() {
        String query = "cats";
        SearchForImageInputData inputData = new SearchForImageInputData(query);

        // Create sample search results to return from the data access object.
        List<SearchImageResult> expectedResults = List.of(
                new SearchImageResult(
                        "photo123",
                        "Alice",
                        "https://example.com/alice",
                        new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB)
                ),
                new SearchImageResult(
                        "photo456",
                        "Bob",
                        "https://example.com/bob",
                        new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB)
                )
        );

        SearchForImageDataAccessInterface dataAccessObject =
                new SearchForImageDataAccessInterface() {
                    @Override
                    public List<SearchImageResult> searchForImages(String receivedQuery) {
                        assertEquals(query, receivedQuery);
                        return expectedResults;
                    }

                    @Override
                    public String[] getPhotoDetails(String photoId) {
                        return null;
                    }

                    @Override
                    public void trackDownload(String downloadLocation) {
                    }

                    @Override
                    public BufferedImage downloadImage(String imageUrl) {
                        return null;
                    }
                };

        OutputRecorder recorder = new OutputRecorder();

        SearchForImageInputBoundary interactor = new SearchForImageInteractor(dataAccessObject, recorder);
        interactor.execute(inputData);

        assertNotNull(recorder.success);
        assertSame(expectedResults, recorder.success.getResults());
        assertEquals(2, recorder.success.getResults().size());
        assertNull(recorder.failure);
    }

    @Test
    void successEmptyResultsTest() {
        String query = "nonexistent image";

        SearchForImageInputData inputData = new SearchForImageInputData(query);

        SearchForImageDataAccessInterface dataAccessObject =
                new SearchForImageDataAccessInterface() {
                    @Override
                    public List<SearchImageResult> searchForImages(String receivedQuery) {
                        assertEquals(query, receivedQuery);
                        return new ArrayList<>();
                    }

                    @Override
                    public String[] getPhotoDetails(String photoId) {
                        return null;
                    }

                    @Override
                    public void trackDownload(String downloadLocation) {
                    }

                    @Override
                    public BufferedImage downloadImage(String imageUrl) {
                        return null;
                    }
                };

        OutputRecorder recorder = new OutputRecorder();
        SearchForImageInputBoundary interactor = new SearchForImageInteractor(dataAccessObject, recorder);
        interactor.execute(inputData);

        assertNotNull(recorder.success);
        assertNotNull(recorder.success.getResults());
        assertTrue(recorder.success.getResults().isEmpty());
        assertNull(recorder.failure);
    }

    @Test
    void failureSearchExceptionTest() {
        String query = "landscape";
        String errorMessage = "Unable to connect to image search service";

        SearchForImageInputData inputData = new SearchForImageInputData(query);

        SearchForImageDataAccessInterface dataAccessObject =
                new SearchForImageDataAccessInterface() {
                    @Override
                    public List<SearchImageResult> searchForImages(String receivedQuery) {
                        assertEquals(query, receivedQuery);
                        throw new RuntimeException(errorMessage);
                    }

                    @Override
                    public String[] getPhotoDetails(String photoId) {
                        return null;
                    }

                    @Override
                    public void trackDownload(String downloadLocation) {
                    }

                    @Override
                    public BufferedImage downloadImage(String imageUrl) {
                        return null;
                    }
                };

        OutputRecorder recorder = new OutputRecorder();
        SearchForImageInputBoundary interactor = new SearchForImageInteractor(dataAccessObject, recorder);
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals(errorMessage, recorder.failure);
    }
}