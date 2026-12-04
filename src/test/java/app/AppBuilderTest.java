package app;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import org.junit.jupiter.api.Test;

/**
 * Tests for the order in which {@link AppBuilder} methods must be called.
 */
class AppBuilderTest {
  /** A placeholder key; building the app does not contact the market data provider. */
  private static final String API_KEY = "test-key";

  @Test
  void removeFromWatchlistBeforeStockInfoIsRejected() throws IOException {
    final AppBuilder builder = new AppBuilder(API_KEY);

    assertThrows(IllegalStateException.class, builder::addRemoveFromWatchlistUseCase);
  }

  @Test
  void removeFromWatchlistAfterStockInfoIsAccepted() throws IOException {
    final AppBuilder builder = new AppBuilder(API_KEY).addViewStockInfoUseCase();

    assertDoesNotThrow(builder::addRemoveFromWatchlistUseCase);
  }
}
