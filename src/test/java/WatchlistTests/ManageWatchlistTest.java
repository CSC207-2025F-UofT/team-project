package WatchlistTests;

import entities.WatchlistMovie;
import entities.WatchlistMovieFactory;
import org.junit.jupiter.api.Test;

import use_case.ManageWatchlist.*;
import use_case.DisplayWatchlist.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class WatchlistTest {

    private final MemoryStore store = new MemoryStore();

    private final RecordingManagePresenter managePresenter =
            new RecordingManagePresenter();

    private final RecordingDisplayPresenter displayPresenter =
            new RecordingDisplayPresenter();

    private final WatchlistMovieFactory factory =
            new WatchlistMovieFactory();

    private final ManageWatchlistInteractor manage =
            new ManageWatchlistInteractor(
                    store, managePresenter, factory);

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

        private ManageWatchlistOutputData success;
        private String error;

        @Override
        public void prepareSuccessView(
                ManageWatchlistOutputData outputData) {
            success = outputData;
            error = null;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
            success = null;
        }
    }

    private static final class RecordingDisplayPresenter
            implements DisplayWatchlistOutputBoundary {

        private DisplayWatchlistOutputData success;
        private String error;

        @Override
        public void prepareSuccessView(
                DisplayWatchlistOutputData outputData) {
            success = outputData;
            error = null;
        }

        @Override
        public void prepareFailView(String errorMessage) {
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

        private final Map<String, List<WatchlistMovie>> entries =
                new HashMap<>();

        @Override
        public boolean isInWatchlist(
                String username, String movieId) {

            for (WatchlistMovie movie : getWatchlist(username)) {
                if (movie.getId().equals(movieId)) {
                    return true;
                }
            }

            return false;
        }

        @Override
        public void addToWatchlist(
                String username, WatchlistMovie movie) {

            entries.computeIfAbsent(
                    username, key -> new ArrayList<>()
            ).add(movie);
        }

        @Override
        public void removeFromWatchlist(
                String username, String movieId) {

            List<WatchlistMovie> movies = entries.get(username);

            if (movies != null) {
                movies.removeIf(
                        movie -> movie.getId().equals(movieId));
            }
        }

        @Override
        public List<WatchlistMovie> getWatchlist(String username) {
            return new ArrayList<>(
                    entries.getOrDefault(
                            username, new ArrayList<>()));
        }
    }
}