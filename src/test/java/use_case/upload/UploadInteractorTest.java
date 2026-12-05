package use_case.upload;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;

import data_access.InMemoryPostDataAccessObject;
import entity.Post;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UploadInteractorTest {

    /** "Today" in every test is 2026-11-29, so the tests don't depend on the real date. */
    private static final Clock FIXED_CLOCK = Clock.fixed(
            LocalDate.of(2026, 11, 29).atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneId.of("UTC"));

    private InMemoryPostDataAccessObject postRepository;

    @BeforeEach
    void setUp() {
        postRepository = new InMemoryPostDataAccessObject();
    }

    @Test
    void successTest() {
        UploadInputData inputData = new UploadInputData(
                "alice", "photos/jupiter.jpg", "  Jupiter tonight  ", "Jupiter", "2026-11-12");
        final boolean[] successCalled = {false};

        UploadOutputBoundary presenter = new UploadOutputBoundary() {
            @Override
            public void prepareSuccessView(UploadOutputData outputData) {
                assertEquals("Jupiter tonight", outputData.getTitle());
                successCalled[0] = true;
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Use case failure is unexpected: " + errorMessage);
            }
        };

        new UploadInteractor(postRepository, presenter, FIXED_CLOCK).execute(inputData);
        assertTrue(successCalled[0], "prepareSuccessView was not called.");

        assertEquals(1, postRepository.getAllPosts().size());
        Post saved = postRepository.getAllPosts().get(0);
        assertEquals("Jupiter tonight", saved.getTitle());
        assertEquals("alice", saved.getUsername());
        assertEquals("Jupiter", saved.getCelestialObject());
        assertEquals(LocalDate.of(2026, 11, 12), saved.getDateTaken());
        assertEquals("photos/jupiter.jpg", saved.getImagePath());
    }

    @Test
    void successPngAndTodayTest() {
        // Uppercase PNG extension and a photo taken today are both allowed.
        UploadInputData inputData = new UploadInputData(
                "alice", "photos/MOON.PNG", "Moon", "Moon", "2026-11-29");
        runSuccessTest(inputData);
    }

    @Test
    void successJpegTest() {
        UploadInputData inputData = new UploadInputData(
                "alice", "photos/orion.jpeg", "Orion", "M42", "2026-01-01");
        runSuccessTest(inputData);
    }

    @Test
    void failureNoImageTest() {
        UploadInputData inputData = new UploadInputData(
                "alice", "", "Jupiter tonight", "Jupiter", "2026-11-12");
        runFailureTest(inputData, "Please select an image.");
    }

    @Test
    void failureNullImageTest() {
        UploadInputData inputData = new UploadInputData(
                "alice", null, "Jupiter tonight", "Jupiter", "2026-11-12");
        runFailureTest(inputData, "Please select an image.");
    }

    @Test
    void failureUnsupportedImageTest() {
        UploadInputData inputData = new UploadInputData(
                "alice", "photos/jupiter.gif", "Jupiter tonight", "Jupiter", "2026-11-12");
        runFailureTest(inputData, "Only JPG and PNG images are supported.");
    }

    @Test
    void failureEmptyTitleTest() {
        UploadInputData inputData = new UploadInputData(
                "alice", "photos/jupiter.jpg", "   ", "Jupiter", "2026-11-12");
        runFailureTest(inputData, "Title cannot be empty.");
    }

    @Test
    void failureEmptyCelestialObjectTest() {
        UploadInputData inputData = new UploadInputData(
                "alice", "photos/jupiter.jpg", "Jupiter tonight", null, "2026-11-12");
        runFailureTest(inputData, "Celestial object cannot be empty.");
    }

    @Test
    void failureInvalidDateTest() {
        UploadInputData inputData = new UploadInputData(
                "alice", "photos/jupiter.jpg", "Jupiter tonight", "Jupiter", "Nov 12");
        runFailureTest(inputData, "Date must be in the format YYYY-MM-DD.");
    }

    @Test
    void failureFutureDateTest() {
        UploadInputData inputData = new UploadInputData(
                "alice", "photos/jupiter.jpg", "Jupiter tonight", "Jupiter", "2026-11-30");
        runFailureTest(inputData, "Date taken cannot be in the future.");
    }

    @Test
    void failureSaveErrorTest() {
        // A DAO that always fails, e.g. because the selected file was deleted.
        UploadDataAccessInterface failingRepository = post -> {
            throw new IOException("File not found");
        };
        UploadInputData inputData = new UploadInputData(
                "alice", "photos/missing.jpg", "Jupiter tonight", "Jupiter", "2026-11-12");
        final boolean[] failCalled = {false};
        UploadOutputBoundary presenter = new UploadOutputBoundary() {
            @Override
            public void prepareSuccessView(UploadOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                assertEquals("Could not save the photo. Please check that the file exists.", errorMessage);
                failCalled[0] = true;
            }
        };

        new UploadInteractor(failingRepository, presenter, FIXED_CLOCK).execute(inputData);
        assertTrue(failCalled[0], "prepareFailView was not called.");
    }

    @Test
    void defaultConstructorUsesSystemClockTest() {
        // A date far in the past is valid no matter what today's real date is.
        UploadInputData inputData = new UploadInputData(
                "alice", "photos/jupiter.jpg", "Jupiter", "Jupiter", "2000-01-01");
        final boolean[] successCalled = {false};
        UploadOutputBoundary presenter = new UploadOutputBoundary() {
            @Override
            public void prepareSuccessView(UploadOutputData outputData) {
                successCalled[0] = true;
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Use case failure is unexpected: " + errorMessage);
            }
        };

        new UploadInteractor(postRepository, presenter).execute(inputData);
        assertTrue(successCalled[0], "prepareSuccessView was not called.");
    }

    private void runSuccessTest(UploadInputData inputData) {
        final boolean[] successCalled = {false};
        UploadOutputBoundary presenter = new UploadOutputBoundary() {
            @Override
            public void prepareSuccessView(UploadOutputData outputData) {
                successCalled[0] = true;
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Use case failure is unexpected: " + errorMessage);
            }
        };

        new UploadInteractor(postRepository, presenter, FIXED_CLOCK).execute(inputData);
        assertTrue(successCalled[0], "prepareSuccessView was not called.");
        assertEquals(1, postRepository.getAllPosts().size());
    }

    /**
     * Runs the interactor, checks that it fails with the expected message,
     * and checks that nothing was saved.
     */
    private void runFailureTest(UploadInputData inputData, String expectedError) {
        final boolean[] failCalled = {false};
        UploadOutputBoundary presenter = new UploadOutputBoundary() {
            @Override
            public void prepareSuccessView(UploadOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                assertEquals(expectedError, errorMessage);
                failCalled[0] = true;
            }
        };

        new UploadInteractor(postRepository, presenter, FIXED_CLOCK).execute(inputData);
        assertTrue(failCalled[0], "prepareFailView was not called.");
        assertTrue(postRepository.getAllPosts().isEmpty(), "Nothing should be saved on failure.");
    }
}
