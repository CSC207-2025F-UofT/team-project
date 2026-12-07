package use_case.Poster;

import interface_adapter.Poster.PosterPresenter;
import interface_adapter.Poster.PosterState;
import interface_adapter.Poster.PosterViewModel;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Unit tests for PosterInteractor (Use Case 5).
 */
final class PosterInteractorTest {

  /** Mock poster image width in pixels. */
  private static final int MOCK_WIDTH = 100;

  /** Mock poster image height in pixels. */
  private static final int MOCK_HEIGHT = 150;

  /**
   * Tests successful retrieval of a valid movie poster image.
   */
  @Test
  void testValidPosterSuccess() {
    BufferedImage mockPoster = new BufferedImage(
        MOCK_WIDTH, MOCK_HEIGHT, BufferedImage.TYPE_INT_RGB);
    BufferedImage mockPlaceholder = new BufferedImage(
        MOCK_WIDTH, MOCK_HEIGHT, BufferedImage.TYPE_INT_RGB);

    PosterDataAccessInterface mockDao = new PosterDataAccessInterface() {
      @Override
      public BufferedImage fetchPosterImage(final String posterUrl) {
        return mockPoster;
      }

      @Override
      public BufferedImage getDefaultPlaceholderImage() {
        return mockPlaceholder;
      }
    };

    PosterViewModel viewModel = new PosterViewModel();
    PosterPresenter presenter = new PosterPresenter(viewModel);
    PosterInteractor interactor = new PosterInteractor(mockDao, presenter);

    interactor.execute(new PosterInputData(
        "Interstellar", "https://image.tmdb.org/t/p/w500/abc.jpg"));

    PosterState state = viewModel.getState();
    assertEquals("Interstellar", state.getMovieTitle());
    assertSame(mockPoster, state.getPosterImage());
    assertFalse(state.isPlaceholder());
  }

  /**
   * Tests fallback to placeholder image when URL is null, blank, or invalid.
   */
  @Test
  void testNullOrInvalidPosterUsesPlaceholder() {
    BufferedImage mockPlaceholder = new BufferedImage(
        MOCK_WIDTH, MOCK_HEIGHT, BufferedImage.TYPE_INT_RGB);

    PosterDataAccessInterface mockDao = new PosterDataAccessInterface() {
      @Override
      public BufferedImage fetchPosterImage(final String posterUrl) {
        fail("Should not attempt network fetch for invalid URL");
        return null;
      }

      @Override
      public BufferedImage getDefaultPlaceholderImage() {
        return mockPlaceholder;
      }
    };

    PosterOutputBoundary mockPresenter = outputData -> {
      assertEquals("Unknown Movie", outputData.getMovieTitle());
      assertSame(mockPlaceholder, outputData.getPosterImage());
      assertTrue(outputData.isPlaceholder());
    };

    PosterInteractor interactor =
        new PosterInteractor(mockDao, mockPresenter);

    interactor.execute(new PosterInputData(
        "Unknown Movie", "https://image.tmdb.org/t/p/w500null"));
    interactor.execute(new PosterInputData("Unknown Movie", ""));
    interactor.execute(new PosterInputData("Unknown Movie", null));
  }

  /**
   * Tests fallback to placeholder image when network fetch fails.
   */
  @Test
  void testNetworkFailureUsesPlaceholder() {
    BufferedImage mockPlaceholder = new BufferedImage(
        MOCK_WIDTH, MOCK_HEIGHT, BufferedImage.TYPE_INT_RGB);

    PosterDataAccessInterface mockDao = new PosterDataAccessInterface() {
      @Override
      public BufferedImage fetchPosterImage(final String posterUrl)
          throws IOException {
        throw new IOException("Simulated network timeout");
      }

      @Override
      public BufferedImage getDefaultPlaceholderImage() {
        return mockPlaceholder;
      }
    };

    PosterOutputBoundary mockPresenter = outputData -> {
      assertEquals("Inception", outputData.getMovieTitle());
      assertSame(mockPlaceholder, outputData.getPosterImage());
      assertTrue(outputData.isPlaceholder());
    };

    PosterInteractor interactor =
        new PosterInteractor(mockDao, mockPresenter);
    interactor.execute(new PosterInputData(
        "Inception", "https://image.tmdb.org/t/p/w500/broken.jpg"));
  }
}
