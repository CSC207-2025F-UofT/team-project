package use_case.images;

import entity.Image;
import entity.Layer;
import entity.Project;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.LoadedProjectDataAccessInterface;
import use_case.import_image.*;
import use_case.search_for_image.SearchForImageDataAccessInterface;
import use_case.search_for_image.SearchImageResult;
import use_case.undo_redo.EditHistory;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ImportImageInteractorTest {

    private ImportImageDataAccessInterface imageDataAccessObject;
    private LoadedProjectDataAccessInterface projectDataAccessObject;
    private SearchForImageDataAccessInterface searchDataAccessObject;
    private OutputRecorder outputRecorder;

    private Project project;
    private BufferedImage testImage;
    private File testFile;

    private boolean validImage;
    private boolean throwReadException;
    private boolean throwSaveException;
    private boolean throwDownloadException;
    private boolean throwPhotoDetailsException;
    private boolean downloadTracked;

    private static class OutputRecorder implements ImportImageOutputBoundary {
        private ImportImageOutputData success;
        private String failure;

        @Override
        public void prepareSuccessView(ImportImageOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String error) {
            failure = error;
        }
    }

    @BeforeEach
    void setUp() {
        project = new Project("Test Project");
        testImage = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
        testFile = new File("test.png");

        validImage = true;
        throwReadException = false;
        throwSaveException = false;
        throwDownloadException = false;
        throwPhotoDetailsException = false;
        downloadTracked = false;

        outputRecorder = new OutputRecorder();

        // Create a fake image data access object
        imageDataAccessObject = new ImportImageDataAccessInterface() {
            @Override
            public boolean isValidImage(File file) {
                return validImage;
            }

            @Override
            public BufferedImage readImage(File file) throws IOException {
                if (throwReadException) {
                    throw new IOException();
                }
                return testImage;
            }

            @Override
            public Path saveImage(BufferedImage image, String projectId) throws IOException {
                if (throwSaveException) {
                    throw new IOException();
                }
                return Path.of("test-images", "test-image.png");
            }

            @Override
            public BufferedImage scaleImage(BufferedImage original, int maxWidth, int maxHeight) {
                assertEquals(500, maxWidth);
                assertEquals(500, maxHeight);
                return original;
            }
        };

        // Create a fake project data access object.
        projectDataAccessObject = new LoadedProjectDataAccessInterface() {
            @Override
            public Project getProject(String projectId) {
                return project;
            }

            @Override
            public void setCurrentProject(Project project) {
            }

            @Override
            public Project getCurrentProject() {
                return null;
            }

            @Override
            public boolean containsProject(String projectId) {
                return false;
            }

            @Override
            public void saveProject(Project project) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void unloadProject(String projectId) {
                throw new UnsupportedOperationException();
            }
        };

        // Create a fake Unsplash data access object.
        searchDataAccessObject = new SearchForImageDataAccessInterface() {
            @Override
            public List<SearchImageResult> searchForImages(String query) {
                throw new UnsupportedOperationException();
            }

            @Override
            public String[] getPhotoDetails(String photoId) {
                if (throwPhotoDetailsException) {
                    throw new RuntimeException();
                }
                return new String[]{"https://example.com/image.png", "https://example.com/download"};
            }

            @Override
            public void trackDownload(String downloadLocation) {
                downloadTracked = true;
            }

            @Override
            public BufferedImage downloadImage(String imageUrl) {
                if (throwDownloadException) {
                    throw new RuntimeException();
                }
                return testImage;
            }
        };
    }

    @Test
    void testImportLocalImageSuccess() {
        ImportImageInteractor interactor = new ImportImageInteractor(imageDataAccessObject, projectDataAccessObject,
                searchDataAccessObject, new EditHistory(), outputRecorder);

        ImportImageInputData inputData = new ImportImageInputData(testFile, project.getId());
        interactor.execute(inputData);

        assertNotNull(outputRecorder.success);
        assertNull(outputRecorder.failure);

        List<Layer> layers = project.getCanvas().getLayers();
        assertEquals(1, layers.size());
        assertInstanceOf(Image.class, layers.get(0));
        assertEquals("Layer 1", layers.get(0).getName());

        assertEquals(layers.get(0).getLayerId(), outputRecorder.success.getImageId());
        assertImagesEqual(testImage, outputRecorder.success.getImage());
        assertEquals(List.of("Layer 1"), outputRecorder.success.getLayerNames());
    }

    @Test
    void testImportLocalImageInvalidFile() {
        validImage = false;

        ImportImageInteractor interactor = new ImportImageInteractor(imageDataAccessObject, projectDataAccessObject,
                searchDataAccessObject, new EditHistory(), outputRecorder);

        ImportImageInputData inputData = new ImportImageInputData(testFile, project.getId());
        interactor.execute(inputData);

        assertNull(outputRecorder.success);
        assertEquals("Invalid image file.", outputRecorder.failure);

        // Check that no image was added to the project
        assertTrue(project.getCanvas().getLayers().isEmpty());
    }

    @Test
    void testImportLocalImageReadFailure() {
        throwReadException = true;

        ImportImageInteractor interactor = new ImportImageInteractor(imageDataAccessObject, projectDataAccessObject,
                searchDataAccessObject, new EditHistory(), outputRecorder);

        ImportImageInputData inputData = new ImportImageInputData(testFile, project.getId());
        interactor.execute(inputData);

        assertNull(outputRecorder.success);
        assertEquals("Failed to read or save image file.", outputRecorder.failure);

        // Check that no image was added to the project
        assertTrue(project.getCanvas().getLayers().isEmpty());
    }

    @Test
    void testImportLocalImageSaveFailure() {
        throwSaveException = true;

        ImportImageInteractor interactor = new ImportImageInteractor(imageDataAccessObject, projectDataAccessObject,
                searchDataAccessObject, new EditHistory(), outputRecorder);

        ImportImageInputData inputData = new ImportImageInputData(testFile, project.getId());
        interactor.execute(inputData);

        assertNull(outputRecorder.success);
        assertEquals("Failed to read or save image file.", outputRecorder.failure);

        // Check that no image was added to the project
        assertTrue(project.getCanvas().getLayers().isEmpty());
    }

    @Test
    void testImportOnlineImageSuccess() {
        ImportImageInteractor interactor = new ImportImageInteractor(imageDataAccessObject, projectDataAccessObject,
                searchDataAccessObject, new EditHistory(), outputRecorder);

        ImportOnlineImageInputData inputData = new ImportOnlineImageInputData("test-photo-id", project.getId());
        interactor.execute(inputData);

        assertNotNull(outputRecorder.success);
        assertNull(outputRecorder.failure);

        assertTrue(downloadTracked);

        List<Layer> layers = project.getCanvas().getLayers();
        assertEquals(1, layers.size());
        assertInstanceOf(Image.class, layers.get(0));
        assertEquals("Layer 1", layers.get(0).getName());

        assertEquals(layers.get(0).getLayerId(), outputRecorder.success.getImageId());
        assertImagesEqual(testImage, outputRecorder.success.getImage());
        assertEquals(List.of("Layer 1"), outputRecorder.success.getLayerNames());
    }

    @Test
    void testImportOnlineImageDownloadFailure() {
        throwDownloadException = true;

        ImportImageInteractor interactor = new ImportImageInteractor(imageDataAccessObject, projectDataAccessObject,
                searchDataAccessObject, new EditHistory(), outputRecorder);

        ImportOnlineImageInputData inputData = new ImportOnlineImageInputData("test-photo-id", project.getId());
        interactor.execute(inputData);

        assertNull(outputRecorder.success);
        assertEquals("Unable to retrieve or import the image.", outputRecorder.failure);

        // Check that no image was added to the project
        assertTrue(project.getCanvas().getLayers().isEmpty());
    }

    @Test
    void testImportOnlineImagePhotoDetailsFailure() {
        throwPhotoDetailsException = true;

        ImportImageInteractor interactor = new ImportImageInteractor(imageDataAccessObject, projectDataAccessObject,
                searchDataAccessObject, new EditHistory(), outputRecorder);

        ImportOnlineImageInputData inputData = new ImportOnlineImageInputData("test-photo-id", project.getId());
        interactor.execute(inputData);

        assertNull(outputRecorder.success);
        assertEquals("Unable to retrieve or import the image.", outputRecorder.failure);

        // Check that no image was added to the project
        assertTrue(project.getCanvas().getLayers().isEmpty());
    }

    @Test
    void testImportOnlineImageSaveFailure() {
        throwSaveException = true;

        ImportImageInteractor interactor = new ImportImageInteractor(imageDataAccessObject, projectDataAccessObject,
                searchDataAccessObject, new EditHistory(), outputRecorder);

        ImportOnlineImageInputData inputData = new ImportOnlineImageInputData("test-photo-id", project.getId());
        interactor.execute(inputData);

        assertNull(outputRecorder.success);
        assertEquals("Unable to save the imported image.", outputRecorder.failure);

        // Check that no image was added to the project
        assertTrue(project.getCanvas().getLayers().isEmpty());
    }


    private void assertImagesEqual(BufferedImage expected, BufferedImage actual) {
        assertEquals(expected.getWidth(), actual.getWidth());
        assertEquals(expected.getHeight(), actual.getHeight());

        for (int x = 0; x < expected.getWidth(); x++) {
            for (int y = 0; y < expected.getHeight(); y++) {
                assertEquals(expected.getRGB(x, y), actual.getRGB(x, y),
                        "Pixel mismatch at (" + x + ", " + y + ")");
            }
        }
    }
}
