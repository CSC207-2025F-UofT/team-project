package use_case.images;

import entity.Image;
import entity.Project;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.InMemoryProjectDataAccessInterface;
import use_case.edit_image.*;
import use_case.undo_redo.EditHistory;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

class EditImageInteractorTest {

    private InMemoryProjectDataAccessInterface projectDataAccessObject;
    private OutputRecorder outputRecorder;
    private EditHistory editHistory;

    private Project project;
    private Image image;
    private BufferedImage testImage;

    private static class OutputRecorder implements EditImageOutputBoundary {
        private MoveImageOutputData moveSuccess;
        private ScaleImageOutputData scaleSuccess;
        private String failure;

        @Override
        public void prepareSuccessView(MoveImageOutputData outputData) {
            moveSuccess = outputData;
        }

        @Override
        public void prepareSuccessView(ScaleImageOutputData outputData) {
            scaleSuccess = outputData;
        }

        @Override
        public void prepareFailView(String error) {
            failure = error;
        }
    }

    @BeforeEach
    void setUp() {
        // Create a project and an image to edit
        project = new Project("Test Project");
        testImage = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
        image = new Image("Test Image", "test.png", testImage);

        project.getCanvas().addLayer(image);

        editHistory = new EditHistory();
        outputRecorder = new OutputRecorder();

        // Create a fake project DAO
        projectDataAccessObject = new InMemoryProjectDataAccessInterface() {
            @Override
            public Project getCurrentProject() {
                return project;
            }

            @Override
            public void save(Project project) {
            }
        };
    }

    @Test
    void testMoveImageSuccess() {
        EditImageInteractor interactor = new EditImageInteractor(projectDataAccessObject, outputRecorder, editHistory);

        EditImageInputData inputData = new EditImageInputData(image.getLayerId(), 200, 150, 0, 0);
        interactor.move(inputData);

        assertNotNull(outputRecorder.moveSuccess);
        assertNull(outputRecorder.scaleSuccess);
        assertNull(outputRecorder.failure);

        assertEquals(200, image.getX());
        assertEquals(150, image.getY());
    }

    @Test
    void testMoveImageNotFound() {
        EditImageInteractor interactor = new EditImageInteractor(projectDataAccessObject, outputRecorder, editHistory);

        EditImageInputData inputData = new EditImageInputData("invalid-id", 200, 150, 0, 0);
        interactor.move(inputData);

        assertNull(outputRecorder.moveSuccess);
        assertEquals("Could not find this image.", outputRecorder.failure);
    }

    @Test
    void testMoveImageOutsideCanvasRightBoundary() {
        EditImageInteractor interactor = new EditImageInteractor(projectDataAccessObject, outputRecorder, editHistory);

        // Try moving the image beyond the right canvas edge (canvas width = 800, image width = 100)
        EditImageInputData inputData = new EditImageInputData(image.getLayerId(), 750, 100, 0, 0);
        interactor.move(inputData);

        assertNull(outputRecorder.moveSuccess);
        assertEquals("The image cannot move outside of the canvas.", outputRecorder.failure);
    }

    @Test
    void testMoveImageOutsideCanvasBottomBoundary() {
        EditImageInteractor interactor = new EditImageInteractor(projectDataAccessObject, outputRecorder, editHistory);

        // Try moving the image beyond the bottom canvas edge (canvas height = 600, image height = 100)
        EditImageInputData inputData = new EditImageInputData(image.getLayerId(), 100, 550, 0, 0);
        interactor.move(inputData);

        assertNull(outputRecorder.moveSuccess);
        assertEquals("The image cannot move outside of the canvas.", outputRecorder.failure);
    }

    @Test
    void testMoveImageNegativeCoordinates() {
        EditImageInteractor interactor = new EditImageInteractor(projectDataAccessObject, outputRecorder, editHistory);

        EditImageInputData inputData = new EditImageInputData(image.getLayerId(), -1, 100, 0, 0);
        interactor.move(inputData);

        assertNull(outputRecorder.moveSuccess);
        assertEquals("The image cannot move outside of the canvas.", outputRecorder.failure);
    }

    @Test
    void testScaleImageSuccess() {
        EditImageInteractor interactor = new EditImageInteractor(projectDataAccessObject, outputRecorder, editHistory);

        EditImageInputData inputData = new EditImageInputData(image.getLayerId(), 0, 0, 200, 150);
        interactor.scale(inputData);

        assertNotNull(outputRecorder.scaleSuccess);
        assertNull(outputRecorder.moveSuccess);
        assertNull(outputRecorder.failure);

        BufferedImage scaledImage = image.getEditedImage();
        assertEquals(200, scaledImage.getWidth());
        assertEquals(150, scaledImage.getHeight());
    }

    @Test
    void testScaleImageNotFound() {
        EditImageInteractor interactor = new EditImageInteractor(projectDataAccessObject, outputRecorder, editHistory);

        EditImageInputData inputData = new EditImageInputData("invalid-id", 0, 0, 200, 150);
        interactor.scale(inputData);

        assertNull(outputRecorder.scaleSuccess);
        assertEquals("Could not find this image.", outputRecorder.failure);
    }

    @Test
    void testScaleImageZeroWidth() {
        EditImageInteractor interactor = new EditImageInteractor(projectDataAccessObject, outputRecorder, editHistory);

        EditImageInputData inputData = new EditImageInputData(image.getLayerId(), 0, 0, 0, 150);
        interactor.scale(inputData);

        assertNull(outputRecorder.scaleSuccess);
        assertEquals("Image dimensions must be positive.", outputRecorder.failure);

        // Check that the original image dimensions were unchanged
        assertEquals(100, image.getEditedImage().getWidth());
        assertEquals(100, image.getEditedImage().getHeight());
    }

    @Test
    void testScaleImageZeroHeight() {
        EditImageInteractor interactor = new EditImageInteractor(projectDataAccessObject, outputRecorder, editHistory);

        EditImageInputData inputData = new EditImageInputData(image.getLayerId(), 0, 0, 200, 0);
        interactor.scale(inputData);

        assertNull(outputRecorder.scaleSuccess);
        assertEquals("Image dimensions must be positive.", outputRecorder.failure);

        // Check that the original image dimensions were unchanged
        assertEquals(100, image.getEditedImage().getWidth());
        assertEquals(100, image.getEditedImage().getHeight());
    }

    @Test
    void testScaleImageNegativeDimensions() {
        EditImageInteractor interactor = new EditImageInteractor(projectDataAccessObject, outputRecorder, editHistory);

        EditImageInputData inputData = new EditImageInputData(image.getLayerId(), 0, 0, -200, -150);
        interactor.scale(inputData);

        assertNull(outputRecorder.scaleSuccess);
        assertEquals("Image dimensions must be positive.", outputRecorder.failure);

        // Check that the original image dimensions were unchanged
        assertEquals(100, image.getEditedImage().getWidth());
        assertEquals(100, image.getEditedImage().getHeight());
    }
}

