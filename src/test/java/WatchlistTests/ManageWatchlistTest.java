package WatchlistTests;

import entities.WatchlistMovie;
import entities.WatchlistMovieFactory;
import org.junit.jupiter.api.Test;

import use_case.ManageWatchlist.ManageWatchlistDataAccessInterface;
import use_case.ManageWatchlist.ManageWatchlistInputData;
import use_case.ManageWatchlist.ManageWatchlistInteractor;
import use_case.ManageWatchlist.ManageWatchlistOutputBoundary;
import use_case.ManageWatchlist.ManageWatchlistOutputData;

import use_case.DisplayWatchlist.DisplayWatchlistDataAccessInterface;
import use_case.DisplayWatchlist.DisplayWatchlistInputData;
import use_case.DisplayWatchlist.DisplayWatchlistInteractor;
import use_case.DisplayWatchlist.DisplayWatchlistOutputBoundary;
import use_case.DisplayWatchlist.DisplayWatchlistOutputData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for managing and displaying user watchlists.
 */
class ManageWatchlistTest {

    /** In-memory storage for watchlist tests. */
    private final MemoryStore store = new MemoryStore();

    /** Records manage watchlist results. */
    private final RecordingManagePresenter managePresenter =
            new RecordingManagePresenter();

    /** Records display watchlist results. */
    private final RecordingDisplayPresenter displayPresenter =
            new RecordingDisplayPresenter();

    /** Factory for creating watchlist movies. */
    private final WatchlistMovieFactory factory =
            new WatchlistMovieFactory();

    /** Interactor for adding and removing movies. */
    private final ManageWatchlistInteractor manage =
            new ManageWatchlistInteractor(
                    store, managePresenter, factory);

    /** Interactor for displaying saved movies. */
    private final DisplayWatchlistInteractor display =
            new DisplayWatchlistInteractor(
                    store, displayPresenter);


    // ==========================
    // MANAGE WATCHLIST: ADD
    // ==========================

    @Test
    void addsMovieSuccessfully() {
        manage.add(new ManageWatchlistInputData(
                "Alex", "10", "Interstellar", "/first.jpg"));

        assertTrue(store.isInWatchlist("Alex", "10"));
        assertEquals(1, store.getWatchlist("Alex").size());

        assertNull(managePresenter.error);
        assertNotNull(managePresenter.success);

        assertEquals("10",
                managePresenter.success.getMovieId());

        assertEquals("Interstellar",
                managePresenter.success.getMovieTitle());

        assertEquals("/first.jpg",
                managePresenter.success.getPosterUrl());

        assertEquals(
                "Interstellar was added to your watchlist.",
                managePresenter.success.getMessage());
    }

    @Test
    void rejectsDuplicateMovie() {
        store.addToWatchlist("Alex",
                factory.create(
                        "10", "Interstellar", "/first.jpg"));

        manage.add(new ManageWatchlistInputData(
                "Alex", "10", "Interstellar", "/first.jpg"));

        assertEquals(
                "Interstellar is already in your watchlist.",
                managePresenter.error);

        assertNull(managePresenter.success);

        assertEquals(1, store.getWatchlist("Alex").size());
    }

    @Test
    void allowsSameMovieForDifferentUsers() {
        store.addToWatchlist("Alex",
                factory.create(
                        "10", "Interstellar", "/first.jpg"));

        manage.add(new ManageWatchlistInputData(
                "Sam", "10", "Interstellar", "/first.jpg"));

        assertTrue(store.isInWatchlist("Alex", "10"));
        assertTrue(store.isInWatchlist("Sam", "10"));

        assertNull(managePresenter.error);
        assertNotNull(managePresenter.success);
    }


    // ==========================
    // MANAGE WATCHLIST: REMOVE
    // ==========================

    @Test
    void removesMovieSuccessfully() {
        store.addToWatchlist("Alex",
                factory.create(
                        "10", "Interstellar", "/first.jpg"));

        manage.remove(new ManageWatchlistInputData(
                "Alex", "10", "Interstellar", "/first.jpg"));

        assertFalse(store.isInWatchlist("Alex", "10"));
        assertTrue(store.getWatchlist("Alex").isEmpty());

        assertNull(managePresenter.error);
        assertNotNull(managePresenter.success);

        assertEquals("10",
                managePresenter.success.getMovieId());

        assertEquals("Interstellar",
                managePresenter.success.getMovieTitle());

        assertEquals("/first.jpg",
                managePresenter.success.getPosterUrl());

        assertEquals(
                "Interstellar was removed from your watchlist.",
                managePresenter.success.getMessage());
    }

    @Test
    void rejectsRemovingNonExistingMovie() {
        manage.remove(new ManageWatchlistInputData(
                "Alex", "10", "Interstellar", "/first.jpg"));

        assertEquals(
                "Interstellar is not in your watchlist.",
                managePresenter.error);

        assertNull(managePresenter.success);

        assertTrue(store.getWatchlist("Alex").isEmpty());
    }

    @Test
    void rejectsRepeatedRemoval() {
        store.addToWatchlist("Alex",
                factory.create(
                        "10", "Interstellar", "/first.jpg"));

        ManageWatchlistInputData input =
                new ManageWatchlistInputData(
                        "Alex", "10", "Interstellar", "/first.jpg");

        manage.remove(input);

        assertFalse(store.isInWatchlist("Alex", "10"));
        assertNotNull(managePresenter.success);

        manage.remove(input);

        assertEquals(
                "Interstellar is not in your watchlist.",
                managePresenter.error);

        assertNull(managePresenter.success);
        assertTrue(store.getWatchlist("Alex").isEmpty());
    }

    @Test
    void removesOnlyCurrentUsersMovie() {
        store.addToWatchlist("Alex",
                factory.create(
                        "10", "Interstellar", "/first.jpg"));

        store.addToWatchlist("Alex",
                factory.create(
                        "20", "Inception", "/second.jpg"));

        store.addToWatchlist("Sam",
                factory.create(
                        "10", "Interstellar", "/first.jpg"));

        manage.remove(new ManageWatchlistInputData(
                "Alex", "10", "Interstellar", "/first.jpg"));

        assertFalse(store.isInWatchlist("Alex", "10"));
        assertTrue(store.isInWatchlist("Alex", "20"));
        assertTrue(store.isInWatchlist("Sam", "10"));

        assertEquals(1, store.getWatchlist("Alex").size());
        assertEquals(1, store.getWatchlist("Sam").size());
    }


    // ==========================
    // DISPLAY WATCHLIST
    // ==========================

    @Test
    void displaysSavedMovies() {
        store.addToWatchlist("Alex",
                factory.create(
                        "10", "Interstellar", "/first.jpg"));

        store.addToWatchlist("Alex",
                factory.create(
                        "20", "Inception", "/second.jpg"));

        display.execute(
                new DisplayWatchlistInputData("Alex"));

        assertNull(displayPresenter.error);
        assertNotNull(displayPresenter.success);

        assertEquals("Alex",
                displayPresenter.success.getUsername());

        assertEquals(2,
                displayPresenter.success.getMovies().size());

        assertEquals("10",
                displayPresenter.success.getMovies().get(0).getId());

        assertEquals("Interstellar",
                displayPresenter.success.getMovies().get(0).getTitle());

        assertEquals("/first.jpg",
                displayPresenter.success.getMovies().get(0).getPosterUrl());

        assertEquals("20",
                displayPresenter.success.getMovies().get(1).getId());

        assertEquals("Inception",
                displayPresenter.success.getMovies().get(1).getTitle());
    }

    @Test
    void displaysEmptyWatchlist() {
        display.execute(
                new DisplayWatchlistInputData("Alex"));

        assertNull(displayPresenter.error);
        assertNotNull(displayPresenter.success);

        assertTrue(
                displayPresenter.success.getMovies().isEmpty());
    }

    @Test
    void rejectsEmptyUsername() {
        display.execute(
                new DisplayWatchlistInputData(""));

        assertEquals(
                "No user is logged in.",
                displayPresenter.error);

        assertNull(displayPresenter.success);
    }

    @Test
    void rejectsNullUsername() {
        display.execute(
                new DisplayWatchlistInputData(null));

        assertEquals(
                "No user is logged in.",
                displayPresenter.error);

        assertNull(displayPresenter.success);
    }

    @Test
    void displaysOnlyCurrentUsersMovies() {
        store.addToWatchlist("Alex",
                factory.create(
                        "10", "Interstellar", "/first.jpg"));

        store.addToWatchlist("Sam",
                factory.create(
                        "20", "Inception", "/second.jpg"));

        display.execute(
                new DisplayWatchlistInputData("Alex"));

        assertNotNull(displayPresenter.success);

        assertEquals(1,
                displayPresenter.success.getMovies().size());

        assertEquals("10",
                displayPresenter.success.getMovies().get(0).getId());
    }


    // ==========================
    // RECORDING PRESENTERS
    // ==========================

    private static final class RecordingManagePresenter
            implements ManageWatchlistOutputBoundary {

        /** Stores the successful manage watchlist result. */
        private ManageWatchlistOutputData success;

        /** Stores the error message. */
        private String error;

        @Override
        public void prepareSuccessView(
                final ManageWatchlistOutputData outputData) {
            success = outputData;
            error = null;
        }

        @Override
        public void prepareFailView(final String errorMessage) {
            error = errorMessage;
            success = null;
        }
    }

    private static final class RecordingDisplayPresenter
            implements DisplayWatchlistOutputBoundary {

        /** Stores the successful display watchlist result. */
        private DisplayWatchlistOutputData success;

        /** Stores the error message. */
        private String error;

        @Override
        public void prepareSuccessView(
                final DisplayWatchlistOutputData outputData) {
            success = outputData;
            error = null;
        }

        @Override
        public void prepareFailView(final String errorMessage) {
            error = errorMessage;
            success = null;
        }
    }


    // ==========================
    // IN-MEMORY DATA ACCESS
    // ==========================

    private static final class MemoryStore
            implements ManageWatchlistDataAccessInterface,
            DisplayWatchlistDataAccessInterface {

        /** Stores watchlist movies for each user. */
        private final Map<String, List<WatchlistMovie>> entries =
                new HashMap<>();

        @Override
        public boolean isInWatchlist(
                final String username, final String movieId) {

            for (WatchlistMovie movie : getWatchlist(username)) {
                if (movie.getId().equals(movieId)) {
                    return true;
                }
            }

            return false;
        }

        @Override
        public void addToWatchlist(
                final String username, final WatchlistMovie movie) {

            entries.computeIfAbsent(
                    username, key -> new ArrayList<>()
            ).add(movie);
        }

        @Override
        public void removeFromWatchlist(
                final String username, final String movieId) {

            List<WatchlistMovie> movies = entries.get(username);

            if (movies != null) {
                movies.removeIf(
                        movie -> movie.getId().equals(movieId));
            }
        }

        @Override
        public List<WatchlistMovie> getWatchlist(final String username) {
            return new ArrayList<>(
                    entries.getOrDefault(
                            username, new ArrayList<>()));
        }
    }
}
