
package use_case.import_spotify_collection;

import entity.Playlist;
import entity.Song;
import entity.SpotifyCollection;
import entity.SpotifyConnection;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.common.CurrentUserDataAccessInterface;
import use_case.connect_spotify.SpotifyConnectionDataAccessInterface;
import use_case.generate_playlist.PlaylistDataAccessInterface;
import use_case.view_spotify_library.SpotifyLibraryDataAccessInterface;
import use_case.view_spotify_library.SpotifyLibraryException;

import static org.junit.jupiter.api.Assertions.*;

class ImportSpotifyCollectionInteractorTest {

    private static final String USER_ID = "alice";
    private static final String SPOTIFY_USER_ID = "spotify-alice";

    private final SpotifyCollection collection =
            new SpotifyCollection(
                    "playlist-123",
                    "My Playlist",
                    1,
                    "",
                    "",
                    false,
                    true
            );

    @Test
    void successfullyImportsCollectionAndSavesPlaylist() {
        Fixture fixture = new Fixture();

        fixture.interactor.execute(
                new ImportSpotifyCollectionInputData(collection));

        assertNotNull(fixture.savedPlaylist);
        assertEquals(USER_ID, fixture.savedUserId);
        assertEquals("Spotify: My Playlist",
                fixture.savedPlaylist.getName());
        assertEquals(
                "spotify:spotify-alice:playlist-123",
                fixture.savedPlaylist.getId()
        );
        assertEquals(1, fixture.savedPlaylist.size());

        assertNotNull(fixture.presenter.successData);
        assertNull(fixture.presenter.failureMessage);
    }

    @Test
    void failsWhenNoUserIsLoggedIn() {
        Fixture fixture = new Fixture();
        fixture.currentUserId = null;

        fixture.interactor.execute(
                new ImportSpotifyCollectionInputData(collection));

        assertFailure(
                fixture,
                "Please log in before importing a Spotify collection."
        );
        assertNull(fixture.savedPlaylist);
    }

    @Test
    void failsWhenNoCollectionWasSelected() {
        Fixture fixture = new Fixture();

        fixture.interactor.execute(
                new ImportSpotifyCollectionInputData(null));

        assertFailure(
                fixture,
                "Select a Spotify collection to import."
        );
        assertNull(fixture.savedPlaylist);
    }

    @Test
    void failsWhenInputDataIsNull() {
        Fixture fixture = new Fixture();

        fixture.interactor.execute(null);

        assertFailure(
                fixture,
                "Select a Spotify collection to import."
        );
        assertNull(fixture.savedPlaylist);
    }

    @Test
    void failsWhenCollectionIsNotImportable() {
        Fixture fixture = new Fixture();

        SpotifyCollection notImportable =
                new SpotifyCollection(
                        "playlist-456",
                        "Someone Else's Playlist",
                        5,
                        "",
                        "",
                        false,
                        false
                );

        fixture.interactor.execute(
                new ImportSpotifyCollectionInputData(notImportable));

        assertFailure(
                fixture,
                "You can only import playlists that you own or collaborate on."
        );
        assertNull(fixture.savedPlaylist);
    }

    @Test
    void failsWhenSpotifyIsNotConnected() {
        Fixture fixture = new Fixture();
        fixture.connection = null;

        fixture.interactor.execute(
                new ImportSpotifyCollectionInputData(collection));

        assertFailure(
                fixture,
                "Connect your Spotify account before importing a collection."
        );
        assertNull(fixture.savedPlaylist);
    }

    @Test
    void failsWhenSpotifyConnectionHasExpired() {
        Fixture fixture = new Fixture();
        fixture.connection = new SpotifyConnection(
                SPOTIFY_USER_ID,
                "Alice",
                "access-token",
                "refresh-token",
                System.currentTimeMillis() - 60000,
                "user-library-read"
        );

        fixture.interactor.execute(
                new ImportSpotifyCollectionInputData(collection));

        assertFailure(
                fixture,
                "Your Spotify session has expired. Reconnect Spotify and try again."
        );
        assertNull(fixture.savedPlaylist);
    }

    @Test
    void failsWhenSpotifyCannotReturnTracks() {
        Fixture fixture = new Fixture();
        fixture.libraryException =
                new SpotifyLibraryException("Spotify API error");

        fixture.interactor.execute(
                new ImportSpotifyCollectionInputData(collection));

        assertFailure(fixture, "Spotify API error");
        assertNull(fixture.savedPlaylist);
    }

    @Test
    void failsWhenPlaylistCannotBeSaved() {
        Fixture fixture = new Fixture();
        fixture.saveException = new RuntimeException("Disk error");

        fixture.interactor.execute(
                new ImportSpotifyCollectionInputData(collection));

        assertFailure(
                fixture,
                "The Spotify collection could not be saved: Disk error"
        );
    }

    @Test
    void treatsNullTracksAsAnEmptyPlaylist() {
        Fixture fixture = new Fixture();
        fixture.tracks = null;

        fixture.interactor.execute(
                new ImportSpotifyCollectionInputData(collection));

        assertNotNull(fixture.savedPlaylist);
        assertTrue(fixture.savedPlaylist.isEmpty());
        assertNotNull(fixture.presenter.successData);
    }

    private static void assertFailure(
            Fixture fixture, String expectedMessage) {
        assertEquals(expectedMessage, fixture.presenter.failureMessage);
        assertNull(fixture.presenter.successData);
    }

    private static class Fixture {

        private String currentUserId = USER_ID;

        private SpotifyConnection connection =
                new SpotifyConnection(
                        SPOTIFY_USER_ID,
                        "Alice",
                        "access-token",
                        "refresh-token",
                        System.currentTimeMillis() + 60000,
                        "user-library-read"
                );

        private List<Song> tracks = Collections.singletonList(
                new Song(
                        "track-1",
                        "Test Song",
                        Collections.singletonList("Test Artist"),
                        "Test Album",
                        2024
                )
        );

        private SpotifyLibraryException libraryException;
        private RuntimeException saveException;

        private Playlist savedPlaylist;
        private String savedUserId;

        private final FakePresenter presenter = new FakePresenter();

        private final CurrentUserDataAccessInterface currentUserDAO =
                () -> currentUserId;

        private final SpotifyConnectionDataAccessInterface connectionDAO =
                new SpotifyConnectionDataAccessInterface() {
                    @Override
                    public void save(
                            String userId, SpotifyConnection value) { }

                    @Override
                    public SpotifyConnection get(String userId) {
                        return connection;
                    }

                    @Override
                    public void delete(String userId) { }
                };

        private final SpotifyLibraryDataAccessInterface libraryDAO =
                new SpotifyLibraryDataAccessInterface() {
                    @Override
                    public List<SpotifyCollection> getCollections(
                            String spotifyUserId, String accessToken) {
                        return Collections.emptyList();
                    }

                    @Override
                    public List<Song> getTracks(
                            String spotifyUserId,
                            SpotifyCollection selectedCollection,
                            String accessToken)
                            throws SpotifyLibraryException {
                        if (libraryException != null) {
                            throw libraryException;
                        }
                        return tracks;
                    }
                };

        private final PlaylistDataAccessInterface playlistDAO =
                new PlaylistDataAccessInterface() {
                    @Override
                    public void savePlaylist(
                            String username, Playlist playlist) {
                        if (saveException != null) {
                            throw saveException;
                        }
                        savedUserId = username;
                        savedPlaylist = playlist;
                    }

                    @Override
                    public List<Playlist> getPlaylists(String username) {
                        return Collections.emptyList();
                    }
                };

        private final ImportSpotifyCollectionInteractor interactor =
                new ImportSpotifyCollectionInteractor(
                        currentUserDAO,
                        connectionDAO,
                        libraryDAO,
                        playlistDAO,
                        presenter
                );
    }

    private static class FakePresenter
            implements ImportSpotifyCollectionOutputBoundary {

        private ImportSpotifyCollectionOutputData successData;
        private String failureMessage;

        @Override
        public void prepareSuccessView(
                ImportSpotifyCollectionOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String message) {
            failureMessage = message;
        }
    }
}
