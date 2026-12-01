package FavoriteUseCaseTests;

import entities.Movie;
import org.junit.jupiter.api.Test;
import use_case.Favorite.FavoriteInputData;
import use_case.Favorite.FavoriteInteractor;
import use_case.Favorite.FavoriteMovieDataAccessInterface;
import use_case.Favorite.FavoriteOutputBoundary;
import use_case.Favorite.FavoriteOutputData;
import use_case.Favorite.RemoveFavoriteInteractor;
import use_case.Favorite.ViewFavoritesInteractor;

import java.util.ArrayList;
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
    void loadsOnlyThisUsersMoviesInOrderEvenWhenOneLookupFails() {
        store.addFavorite("Alex", 20);
        store.addFavorite("Alex", 10);
        store.addFavorite("Sam", 30);
        Movie movie = new Movie("First film", "", "", 20, "/first.jpg");
        ViewFavoritesInteractor view = new ViewFavoritesInteractor(store, id -> id == 20 ? movie : null);
        List<Integer> displayed = new ArrayList<>();

        view.execute("Alex", (id, title, poster) -> {
            displayed.add(id);
            if (id == 20) {
                assertEquals("First film", title);
                assertEquals(movie.getPosterPath(), poster);
            } else {
                assertNull(title);
                assertNull(poster);
            }
        });
        assertEquals(List.of(20, 10), displayed);
    }

    @Test
    void removesOnlyThisUsersMovieAndReportsRepeatedRemoval() {
        store.addFavorite("Alex", 10);
        store.addFavorite("Alex", 20);
        store.addFavorite("Sam", 10);
        RemoveFavoriteInteractor remove = new RemoveFavoriteInteractor(store);

        assertTrue(remove.execute("Alex", 10));
        assertFalse(remove.execute("Alex", 10));
        assertEquals(List.of(20), store.getFavoriteMovieIds("Alex"));
        assertTrue(store.isFavorite("Sam", 10));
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

        @Override
        public boolean removeFavorite(String username, int movieId) {
            Set<Integer> ids = entries.get(username);
            return ids != null && ids.remove(movieId);
        }
    }
}
