package use_case.explore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import data_access.InMemoryPostDataAccessObject;
import entity.Post;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ExploreInteractorTest {

    private InMemoryPostDataAccessObject postRepository;

    @BeforeEach
    void setUp() {
        postRepository = new InMemoryPostDataAccessObject();
    }

    @Test
    void successGroupsByUserNewestFirstTest() {
        postRepository.save(new Post("Old moon", "alice", "Moon", LocalDate.of(2026, 1, 5), "a1.jpg"));
        postRepository.save(new Post("Orion", "bob", "M42", LocalDate.of(2026, 3, 1), "b1.jpg"));
        postRepository.save(new Post("New jupiter", "alice", "Jupiter", LocalDate.of(2026, 2, 10), "a2.jpg"));

        ExploreOutputData output = runSuccessTest();

        // bob's newest photo (Mar 1) is newer than alice's (Feb 10), so bob comes first.
        assertEquals(List.of("bob", "alice"), output.getUsernames());

        List<PhotoOutputData> alicePhotos = output.getPhotos("alice");
        assertEquals(2, alicePhotos.size());
        assertEquals("New jupiter", alicePhotos.get(0).getTitle());
        assertEquals("Old moon", alicePhotos.get(1).getTitle());

        PhotoOutputData orion = output.getPhotos("bob").get(0);
        assertEquals("Orion", orion.getTitle());
        assertEquals("M42", orion.getCelestialObject());
        assertEquals("2026-03-01", orion.getDateTaken());
        assertEquals("b1.jpg", orion.getImagePath());
    }

    @Test
    void successSingleUserTest() {
        postRepository.save(new Post("Moon", "carol", "Moon", LocalDate.of(2026, 5, 5), "c1.jpg"));

        ExploreOutputData output = runSuccessTest();

        assertEquals(List.of("carol"), output.getUsernames());
        assertEquals(1, output.getPhotos("carol").size());
    }

    @Test
    void unknownUserHasNoPhotosTest() {
        postRepository.save(new Post("Moon", "carol", "Moon", LocalDate.of(2026, 5, 5), "c1.jpg"));

        ExploreOutputData output = runSuccessTest();

        assertTrue(output.getPhotos("nobody").isEmpty());
    }

    @Test
    void failureNothingToExploreTest() {
        runFailureTest(postRepository, "Nothing to explore yet.");
    }

    @Test
    void failureLoadErrorTest() {
        ExploreDataAccessInterface failingRepository = () -> {
            throw new IOException("Cannot read file");
        };
        runFailureTest(failingRepository, "Could not load photos.");
    }

    /**
     * Runs the interactor and returns the output data passed to the success view.
     */
    private ExploreOutputData runSuccessTest() {
        final ExploreOutputData[] result = {null};
        ExploreOutputBoundary presenter = new ExploreOutputBoundary() {
            @Override
            public void prepareSuccessView(ExploreOutputData outputData) {
                result[0] = outputData;
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Use case failure is unexpected: " + errorMessage);
            }
        };

        new ExploreInteractor(postRepository, presenter).execute();
        assertTrue(result[0] != null, "prepareSuccessView was not called.");
        return result[0];
    }

    /**
     * Runs the interactor and checks that it fails with the expected message.
     */
    private void runFailureTest(ExploreDataAccessInterface repository, String expectedError) {
        final boolean[] failCalled = {false};
        ExploreOutputBoundary presenter = new ExploreOutputBoundary() {
            @Override
            public void prepareSuccessView(ExploreOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                assertEquals(expectedError, errorMessage);
                failCalled[0] = true;
            }
        };

        new ExploreInteractor(repository, presenter).execute();
        assertTrue(failCalled[0], "prepareFailView was not called.");
    }
}
