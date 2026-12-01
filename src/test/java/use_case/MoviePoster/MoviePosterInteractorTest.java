package use_case.MoviePoster;

import interface_adapter.MoviePoster.MoviePosterPresenter;
import interface_adapter.MoviePoster.MoviePosterState;
import interface_adapter.MoviePoster.MoviePosterViewModel;
import org.junit.jupiter.api.Test;
import use_case.MoviePoster.MoviePosterDataAccessInterface;
import use_case.MoviePoster.MoviePosterInputData;
import use_case.MoviePoster.MoviePosterInteractor;
import use_case.MoviePoster.MoviePosterOutputBoundary;

import java.awt.image.BufferedImage;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for MoviePosterInteractor (Use Case 5).
 */
class MoviePosterInteractorTest {

    @Test
    void testValidPosterSuccess() {
        BufferedImage mockPoster = new BufferedImage(100, 150, BufferedImage.TYPE_INT_RGB);
        BufferedImage mockPlaceholder = new BufferedImage(100, 150, BufferedImage.TYPE_INT_RGB);

        MoviePosterDataAccessInterface mockDao = new MoviePosterDataAccessInterface() {
            @Override
            public BufferedImage fetchPosterImage(String posterUrl) {
                return mockPoster;
            }

            @Override
            public BufferedImage getDefaultPlaceholderImage() {
                return mockPlaceholder;
            }
        };

        MoviePosterViewModel viewModel = new MoviePosterViewModel();
        MoviePosterPresenter presenter = new MoviePosterPresenter(viewModel);
        MoviePosterInteractor interactor = new MoviePosterInteractor(mockDao, presenter);

        interactor.execute(new MoviePosterInputData("Interstellar", "https://image.tmdb.org/t/p/w500/abc.jpg"));

        MoviePosterState state = viewModel.getState();
        assertEquals("Interstellar", state.getMovieTitle());
        assertSame(mockPoster, state.getPosterImage());
        assertFalse(state.isPlaceholder());
    }

    @Test
    void testNullOrInvalidPosterUsesPlaceholder() {
        BufferedImage mockPlaceholder = new BufferedImage(100, 150, BufferedImage.TYPE_INT_RGB);

        MoviePosterDataAccessInterface mockDao = new MoviePosterDataAccessInterface() {
            @Override
            public BufferedImage fetchPosterImage(String posterUrl) {
                fail("Should not attempt network fetch when URL is null, blank, or ends with null");
                return null;
            }

            @Override
            public BufferedImage getDefaultPlaceholderImage() {
                return mockPlaceholder;
            }
        };

        MoviePosterOutputBoundary mockPresenter = outputData -> {
            assertEquals("Unknown Movie", outputData.getMovieTitle());
            assertSame(mockPlaceholder, outputData.getPosterImage());
            assertTrue(outputData.isPlaceholder());
        };

        MoviePosterInteractor interactor = new MoviePosterInteractor(mockDao, mockPresenter);

        interactor.execute(new MoviePosterInputData("Unknown Movie", "https://image.tmdb.org/t/p/w500null"));
        interactor.execute(new MoviePosterInputData("Unknown Movie", ""));
        interactor.execute(new MoviePosterInputData("Unknown Movie", null));
    }

    @Test
    void testNetworkFailureUsesPlaceholder() {
        BufferedImage mockPlaceholder = new BufferedImage(100, 150, BufferedImage.TYPE_INT_RGB);

        MoviePosterDataAccessInterface mockDao = new MoviePosterDataAccessInterface() {
            @Override
            public BufferedImage fetchPosterImage(String posterUrl) throws IOException {
                throw new IOException("Simulated network timeout");
            }

            @Override
            public BufferedImage getDefaultPlaceholderImage() {
                return mockPlaceholder;
            }
        };

        MoviePosterOutputBoundary mockPresenter = outputData -> {
            assertEquals("Inception", outputData.getMovieTitle());
            assertSame(mockPlaceholder, outputData.getPosterImage());
            assertTrue(outputData.isPlaceholder());
        };

        MoviePosterInteractor interactor = new MoviePosterInteractor(mockDao, mockPresenter);
        interactor.execute(new MoviePosterInputData("Inception", "https://image.tmdb.org/t/p/w500/broken.jpg"));
    }
}