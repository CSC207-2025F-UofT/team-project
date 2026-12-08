
package use_case.view_spotify_library;

import entity.SpotifyCollection;
import entity.SpotifyConnection;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.common.CurrentUserDataAccessInterface;
import use_case.connect_spotify.SpotifyConnectionDataAccessInterface;

import static org.junit.jupiter.api.Assertions.*;

class ViewSpotifyLibraryInteractorTest {

    private static final String USER_ID = "alice";
    private static final String SPOTIFY_USER_ID = "spotify-alice";
    private static final String ACCESS_TOKEN = "access-token";

    private SpotifyConnectionDataAccessInterface connections;
    private SpotifyLibraryDataAccessInterface library;
    private FakePresenter presenter;
    private ViewSpotifyLibraryInteractor interactor;

    private SpotifyConnection connection;

    @BeforeEach
    void setUp() {
        connection = new SpotifyConnection(
                SPOTIFY_USER_ID,
                "Alice",
                ACCESS_TOKEN,
                "refresh-token",
                System.currentTimeMillis() + 60000,
                "user-library-read"
        );

        connections = new SpotifyConnectionDataAccessInterface() {
            @Override
            public void save(String userId, SpotifyConnection value) { }

            @Override
            public SpotifyConnection get(String userId) {
                return connection;
            }

            @Override
            public void delete(String userId) { }
        };

        library = new SpotifyLibraryDataAccessInterface() {
            @Override
            public List<SpotifyCollection> getCollections(
                    String spotifyUserId, String accessToken) {
                return Collections.emptyList();
            }

            @Override
            public List<entity.Song> getTracks(
                    String spotifyUserId,
                    SpotifyCollection collection,
                    String accessToken) {
                return Collections.emptyList();
            }
        };

        presenter = new FakePresenter();

        interactor = new ViewSpotifyLibraryInteractor(
                () -> USER_ID,
                connections,
                library,
                presenter
        );
    }

    @Test
    void successfullyLoadsSpotifyCollections() {
        List<SpotifyCollection> collections = Arrays.asList(
                new SpotifyCollection(
                        "playlist-1", "Favorites", 10,
                        "", "", false, true),
                new SpotifyCollection(
                        "playlist-2", "Workout", 20,
                        "", "", false, true)
        );

        library = new FakeLibrary(collections, null);

        interactor = new ViewSpotifyLibraryInteractor(
                () -> USER_ID, connections, library, presenter);

        interactor.execute();

        assertNotNull(presenter.successData);
        assertEquals(2, presenter.successData.getCollections().size());
        assertEquals("Favorites",
                presenter.successData.getCollections().get(0).getName());
        assertNull(presenter.failureMessage);
    }

    @Test
    void failsWhenNoUserIsLoggedIn() {
        interactor = new ViewSpotifyLibraryInteractor(
                () -> null, connections, library, presenter);

        interactor.execute();

        assertEquals(
                "Please log in before viewing your Spotify library.",
                presenter.failureMessage
        );
        assertNull(presenter.successData);
    }

    @Test
    void failsWhenSpotifyIsNotConnected() {
        SpotifyConnectionDataAccessInterface noConnection =
                new SpotifyConnectionDataAccessInterface() {
                    @Override
                    public void save(String userId, SpotifyConnection value) { }

                    @Override
                    public SpotifyConnection get(String userId) {
                        return null;
                    }

                    @Override
                    public void delete(String userId) { }
                };

        interactor = new ViewSpotifyLibraryInteractor(
                () -> USER_ID, noConnection, library, presenter);

        interactor.execute();

        assertEquals(
                "Connect your Spotify account first.",
                presenter.failureMessage
        );
        assertNull(presenter.successData);
    }

    @Test
    void failsWhenSpotifyConnectionHasExpired() {
        connection = new SpotifyConnection(
                SPOTIFY_USER_ID,
                "Alice",
                ACCESS_TOKEN,
                "refresh-token",
                System.currentTimeMillis() - 60000,
                "user-library-read"
        );

        interactor.execute();

        assertEquals(
                "Your Spotify session has expired. Reconnect Spotify and try again.",
                presenter.failureMessage
        );
        assertNull(presenter.successData);
    }

    @Test
    void failsWhenSpotifyLibraryCannotBeLoaded() {
        library = new FakeLibrary(
                Collections.emptyList(),
                new SpotifyLibraryException("Spotify API error")
        );

        interactor = new ViewSpotifyLibraryInteractor(
                () -> USER_ID, connections, library, presenter);

        interactor.execute();

        assertEquals("Spotify API error", presenter.failureMessage);
        assertNull(presenter.successData);
    }

    @Test
    void treatsNullCollectionListAsEmptyList() {
        library = new FakeLibrary(null, null);

        interactor = new ViewSpotifyLibraryInteractor(
                () -> USER_ID, connections, library, presenter);

        interactor.execute();

        assertNotNull(presenter.successData);
        assertTrue(presenter.successData.getCollections().isEmpty());
    }

    private static class FakeLibrary
            implements SpotifyLibraryDataAccessInterface {

        private final List<SpotifyCollection> collections;
        private final SpotifyLibraryException exception;

        FakeLibrary(
                List<SpotifyCollection> collections,
                SpotifyLibraryException exception) {
            this.collections = collections;
            this.exception = exception;
        }

        @Override
        public List<SpotifyCollection> getCollections(
                String spotifyUserId, String accessToken)
                throws SpotifyLibraryException {
            if (exception != null) {
                throw exception;
            }
            return collections;
        }

        @Override
        public List<entity.Song> getTracks(
                String spotifyUserId,
                SpotifyCollection collection,
                String accessToken) {
            return Collections.emptyList();
        }
    }

    private static class FakePresenter
            implements ViewSpotifyLibraryOutputBoundary {

        private ViewSpotifyLibraryOutputData successData;
        private String failureMessage;

        @Override
        public void prepareSuccessView(
                ViewSpotifyLibraryOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String message) {
            failureMessage = message;
        }
    }
}
