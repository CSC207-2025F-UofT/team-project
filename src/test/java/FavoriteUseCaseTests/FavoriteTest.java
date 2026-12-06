package FavoriteUseCaseTests;

import data_access.FavoriteDataAccessObject;
import interface_adapter.Favorite.FavoriteController;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import use_case.Favorite.FavoriteInputData;
import use_case.Favorite.FavoriteInteractor;
import use_case.Favorite.FavoriteMovieDataAccessInterface;
import use_case.Favorite.FavoriteOutputBoundary;
import use_case.Favorite.FavoriteOutputData;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Exercises the favorites interactors with an in-memory store and a recording output boundary. */
class FavoriteTest {
    private final MemoryStore store = new MemoryStore();
    private final RecordingPresenter presenter = new RecordingPresenter();
    private final FavoriteInteractor add = new FavoriteInteractor(store, presenter);

    @Test
    void addsSelectedMovieAndReportsSuccess() {
        add.addFavorite(new FavoriteInputData("Alex", 10));

        assertEquals(List.of(10), store.getFavoriteMovieIds("Alex"));
        assertNull(presenter.error);
        assertNotNull(presenter.success);
        assertEquals("Alex", presenter.success.getUsername());
        assertEquals(10, presenter.success.getTmdbMovieId());
        assertEquals("Added to your favourites.", presenter.success.getMessage());
    }

    @Test
    void savesDifferentMoviesWithTheSameTitleById() {
        FavoriteController controller = new FavoriteController(add);
        controller.addFavorite("Alex", 10, "Dune");
        controller.addFavorite("Alex", 20, "Dune");
        assertEquals(List.of(10, 20), store.getFavoriteMovieIds("Alex"));
        assertEquals(20, presenter.success.getTmdbMovieId());
    }

    @Test
    void reportsDuplicateForSameAccount() {
        store.addFavorite("Alex", 10);
        add.addFavorite(new FavoriteInputData("Alex", 10));

        assertEquals("This movie is already in your favourites.", presenter.error);
        assertNull(presenter.success);
        assertEquals(List.of(10), store.getFavoriteMovieIds("Alex"));
    }

    @Test
    void rejectsBlankUsernameBeforeSaving() {
        add.addFavorite(new FavoriteInputData(" ", 10));

        assertEquals("Please sign in before adding a favourite.", presenter.error);
        assertNull(presenter.success);
        assertTrue(store.getFavoriteMovieIds(" ").isEmpty());
    }

    @Test
    void rejectsInvalidMovieIdBeforeSaving() {
        add.addFavorite(new FavoriteInputData("Alex", 0));

        assertEquals("The selected movie has an invalid TMDB id.", presenter.error);
        assertNull(presenter.success);
        assertTrue(store.getFavoriteMovieIds("Alex").isEmpty());
    }

    @Test
    void galleryReadsAndRemovesOnlyTheCurrentUsersMovies(@TempDir Path directory) {
        String path = directory.resolve("favorites.json").toString();
        FavoriteDataAccessObject dao = new FavoriteDataAccessObject(path);
        dao.addFavorite("Alex", 10);
        dao.addFavorite("Alex", 20);
        dao.addFavorite("Sam", 10);
        assertEquals(List.of(10, 20), dao.getFavoriteMovieIds("Alex"));
        assertTrue(dao.removeFavorite("Alex", 10));
        assertFalse(dao.removeFavorite("Alex", 10));

        FavoriteDataAccessObject reopened = new FavoriteDataAccessObject(path);
        assertEquals(List.of(20), reopened.getFavoriteMovieIds("Alex"));
        assertEquals(List.of(10), reopened.getFavoriteMovieIds("Sam"));
    }

    private static final class RecordingPresenter implements FavoriteOutputBoundary {
        private FavoriteOutputData success;
        private String error;

        @Override
        public void prepareSuccessView(FavoriteOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String message) {
            error = message;
        }
    }

    private static final class MemoryStore implements FavoriteMovieDataAccessInterface {
        private final Map<String, Set<Integer>> entries = new HashMap<>();

        @Override
        public boolean addFavorite(String username, int movieId) {
            return entries.computeIfAbsent(username, key -> new LinkedHashSet<>()).add(movieId);
        }

        @Override
        public boolean isFavorite(String username, int movieId) {
            return entries.getOrDefault(username, Set.of()).contains(movieId);
        }

        @Override
        public List<Integer> getFavoriteMovieIds(String username) {
            return List.copyOf(entries.getOrDefault(username, Set.of()));
        }

    }
}
