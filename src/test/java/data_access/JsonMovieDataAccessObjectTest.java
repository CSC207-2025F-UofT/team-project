package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Movie;
import entity.Review;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class JsonMovieDataAccessObjectTest {

  @TempDir
  Path tempDir;

  private static Review createSampleReview(int movieId, String title, double rating) {
    return new Review(
        new Movie(movieId, title, 2010, Set.of("Sci-Fi", "Action"), "Christopher Nolan",
            "Sample overview.", "", 148),
        rating,
        "Sample review.",
        LocalDate.of(2026, 10, 3)
    );
  }

  @Test
  void newFileStartsWithBlankWatchlist() {
    final Path jsonPath = tempDir.resolve("data").resolve("movies.json");
    final JsonMovieDataAccessObject dao = new JsonMovieDataAccessObject(jsonPath.toString());

    assertTrue(Files.exists(jsonPath));
    assertTrue(dao.getAllReviews().isEmpty());
  }

  @Test
  void savesLoadsAndRemovesReviews() {
    final Path jsonPath = tempDir.resolve("movies.json");
    final JsonMovieDataAccessObject dao = new JsonMovieDataAccessObject(jsonPath.toString());

    dao.saveReview(createSampleReview(27205, "Inception", 4.5));
    dao.saveReview(createSampleReview(496243, "Parasite", 5.0));

    final JsonMovieDataAccessObject reloaded = new JsonMovieDataAccessObject(jsonPath.toString());
    final List<Review> reviews = reloaded.getAllReviews();
    assertEquals(2, reviews.size());
    assertTrue(reloaded.existsById(27205));
    assertNotNull(reloaded.getReview(496243));
    assertEquals("Parasite", reloaded.getReview(496243).getMovie().getTitle());

    reloaded.removeReview(27205);
    assertFalse(reloaded.existsById(27205));
    assertEquals(1, reloaded.getAllReviews().size());
  }
}
