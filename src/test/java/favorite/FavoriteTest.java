package favorite;

import data_access.FavoriteDataAccessObject;
import interface_adapter.Favorite.FavoriteController;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.Test;
import use_case.Favorite.FavoriteInputData;
import use_case.Favorite.FavoriteInteractor;
import use_case.Favorite.FavoriteMovieDataAccessInterface;
import use_case.Favorite.FavoriteOutputBoundary;
import use_case.Favorite.FavoriteOutputData;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests adding favorites and reporting results to the presenter. */
class FavoriteTest {
    /** Identifier of the first movie. */
    private static final int FIRST_ID = 10;
    /** Identifier of the second movie. */
    private static final int SECOND_ID = 20;
    /** Favorites saved during this test. */
    private final MemoryStore store = new MemoryStore();
    /** Captures the result of the use case. */
    private final RecordingPresenter presenter = new RecordingPresenter();
    /** Interactor under test. */
    private final FavoriteInteractor add = new FavoriteInteractor(store,
            presenter);

    @Test
    void addsSelectedMovieAndReportsSuccess() {
        add.addFavorite(new FavoriteInputData("Alex", FIRST_ID));

        assertEquals(List.of(FIRST_ID), store.getFavoriteMovieIds("Alex"));
        assertNull(presenter.error);
        assertNotNull(presenter.success);
        assertEquals("Alex", presenter.success.getUsername());
        assertEquals(FIRST_ID, presenter.success.getTmdbMovieId());
        assertEquals("Added to your favourites.",
                presenter.success.getMessage());
    }

    @Test
    void savesDifferentMoviesWithTheSameTitleById() {
        FavoriteController controller = new FavoriteController(add);
        controller.addFavorite("Alex", FIRST_ID, "Dune");
        controller.addFavorite("Alex", SECOND_ID, "Dune");
        assertEquals(List.of(FIRST_ID, SECOND_ID),
                store.getFavoriteMovieIds("Alex"));
        assertEquals(SECOND_ID, presenter.success.getTmdbMovieId());
    }

    @Test
    void reportsDuplicateForSameAccount() {
        store.addFavorite("Alex", FIRST_ID);
        add.addFavorite(new FavoriteInputData("Alex", FIRST_ID));

        assertEquals("This movie is already in your favourites.",
                presenter.error);
        assertNull(presenter.success);
        assertEquals(List.of(FIRST_ID), store.getFavoriteMovieIds("Alex"));
    }

    @Test
    void rejectsBlankUsernameBeforeSaving() {
        add.addFavorite(new FavoriteInputData(" ", FIRST_ID));

        assertEquals("Please sign in before adding a favourite.",
                presenter.error);
        assertNull(presenter.success);
        assertTrue(store.getFavoriteMovieIds(" ").isEmpty());
    }

    @Test
    void rejectsInvalidMovieIdBeforeSaving() {
        add.addFavorite(new FavoriteInputData("Alex", 0));

        assertEquals("The selected movie has an invalid TMDB id.",
                presenter.error);
        assertNull(presenter.success);
        assertTrue(store.getFavoriteMovieIds("Alex").isEmpty());
    }

    @Test
    void galleryReadsAndRemovesOnlyTheCurrentUsersMovies(
            @TempDir final Path directory) {
        String path = directory.resolve("favorites.json").toString();
        FavoriteDataAccessObject dao = new FavoriteDataAccessObject(path);
        dao.addFavorite("Alex", FIRST_ID);
        dao.addFavorite("Alex", SECOND_ID);
        dao.addFavorite("Sam", FIRST_ID);
        assertEquals(List.of(FIRST_ID, SECOND_ID),
                dao.getFavoriteMovieIds("Alex"));
        assertTrue(dao.removeFavorite("Alex", FIRST_ID));
        assertFalse(dao.removeFavorite("Alex", FIRST_ID));

        FavoriteDataAccessObject reopened = new FavoriteDataAccessObject(path);
        assertEquals(List.of(SECOND_ID), reopened.getFavoriteMovieIds("Alex"));
        assertEquals(List.of(FIRST_ID), reopened.getFavoriteMovieIds("Sam"));
    }

    private static final class RecordingPresenter
            implements FavoriteOutputBoundary {
        /** Most recent successful result. */
        private FavoriteOutputData success;
        /** Most recent failure message. */
        private String error;

        @Override
        public void prepareSuccessView(final FavoriteOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(final String message) {
            error = message;
        }
    }

    private static final class MemoryStore
            implements FavoriteMovieDataAccessInterface {
        /** Movie identifiers stored for each user. */
        private final Map<String, Set<Integer>> entries = new HashMap<>();

        @Override
        public boolean addFavorite(final String username, final int movieId) {
            return entries.computeIfAbsent(username,
                    key -> new LinkedHashSet<>()).add(movieId);
        }

        @Override
        public boolean isFavorite(final String username, final int movieId) {
            return entries.getOrDefault(username, Set.of()).contains(movieId);
        }

        @Override
        public List<Integer> getFavoriteMovieIds(final String username) {
            return List.copyOf(entries.getOrDefault(username, Set.of()));
        }

    }
}
