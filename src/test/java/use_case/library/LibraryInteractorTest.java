package use_case.library;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Playlist;
import entity.Song;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.common.CurrentUserDataAccessInterface;
import use_case.generate_playlist.LikedSongsDataAccessInterface;

/**
 * Unit tests for {@link LibraryInteractor}.
 */
class LibraryInteractorTest {

    private FakeCurrentUserDao currentUserDao;
    private InMemoryLibraryPlaylistDao playlistDao;
    private FakeLikedSongsDao likedSongsDao;
    private RecordingLibraryPresenter presenter;
    private LibraryInteractor interactor;

    private Song songA;
    private Song songB;

    @BeforeEach
    void setUp() {
        currentUserDao = new FakeCurrentUserDao("arjun");
        playlistDao = new InMemoryLibraryPlaylistDao();
        songA = new Song(
                "id-1", "Blinding Lights", Collections.singletonList("The Weeknd"),
                Collections.singletonList("art-1"), "After Hours",
                Collections.singletonList("synthpop"), 2020, "ISRC1");
        songB = new Song(
                "id-2", "Get Lucky", Collections.singletonList("Daft Punk"),
                Collections.singletonList("art-2"), "Random Access Memories",
                Collections.singletonList("electronic"), 2013, "ISRC2");
        likedSongsDao = new FakeLikedSongsDao(Arrays.asList(songA, songB));
        presenter = new RecordingLibraryPresenter();
        interactor = new LibraryInteractor(
                currentUserDao, playlistDao, likedSongsDao, presenter);
    }

    @Test
    void loadLibraryIncludesLikedSongsAndUserPlaylists() {
        playlistDao.savePlaylist("arjun",
                new Playlist("pl-1", "Night Drive", Collections.singletonList(songA)));

        interactor.loadLibrary();

        assertNull(presenter.lastError);
        assertNotNull(presenter.lastLibrary);
        assertEquals(2, presenter.lastLibrary.getPlaylists().size());

        final PlaylistSummary liked = presenter.lastLibrary.getPlaylists().get(0);
        assertEquals(LibraryInputBoundary.LIKED_SONGS_ID, liked.getId());
        assertEquals(2, liked.getTrackCount());
        assertFalse(liked.isEditable());

        final PlaylistSummary custom = presenter.lastLibrary.getPlaylists().get(1);
        assertEquals("Night Drive", custom.getName());
        assertEquals(1, custom.getTrackCount());
        assertTrue(custom.isEditable());
    }

    @Test
    void openLikedSongsPresentsReadOnlyCollection() {
        interactor.openPlaylist(LibraryInputBoundary.LIKED_SONGS_ID);

        assertNull(presenter.lastError);
        assertNotNull(presenter.lastTracks);
        assertEquals("Liked Songs", presenter.lastTracks.getPlaylistName());
        assertEquals(2, presenter.lastTracks.getSongs().size());
        assertFalse(presenter.lastTracks.isEditable());
    }

    @Test
    void openMissingPlaylistFails() {
        interactor.openPlaylist("does-not-exist");

        assertNotNull(presenter.lastError);
        assertNull(presenter.lastTracks);
    }

    @Test
    void createPlaylistPersistsAndOpensNewPlaylist() {
        interactor.createPlaylist("Gym Mix");

        assertNull(presenter.lastError);
        assertEquals(1, playlistDao.getPlaylists("arjun").size());
        assertEquals("Gym Mix", presenter.lastTracks.getPlaylistName());
        assertTrue(presenter.lastTracks.isEditable());
        assertTrue(presenter.lastLibrary.getStatusMessage().contains("Gym Mix"));
    }

    @Test
    void createPlaylistRejectsEmptyReservedAndDuplicateNames() {
        interactor.createPlaylist("   ");
        assertNotNull(presenter.lastError);

        presenter.reset();
        interactor.createPlaylist("Liked Songs");
        assertNotNull(presenter.lastError);

        presenter.reset();
        interactor.createPlaylist("Study");
        assertNull(presenter.lastError);

        presenter.reset();
        interactor.createPlaylist("study");
        assertNotNull(presenter.lastError);
    }

    @Test
    void addSongToPlaylistPersistsAndBlocksDuplicates() {
        playlistDao.savePlaylist("arjun",
                new Playlist("pl-1", "Favorites", Collections.<Song>emptyList()));

        interactor.addSongToPlaylist("pl-1", songA);

        assertNull(presenter.lastError);
        assertEquals(1, playlistDao.getPlaylistById("arjun", "pl-1").getSongs().size());

        presenter.reset();
        interactor.addSongToPlaylist("pl-1", songA);
        assertNotNull(presenter.lastError);
        assertEquals(1, playlistDao.getPlaylistById("arjun", "pl-1").getSongs().size());
    }

    @Test
    void addSongToLikedSongsFails() {
        interactor.addSongToPlaylist(LibraryInputBoundary.LIKED_SONGS_ID, songA);
        assertNotNull(presenter.lastError);
    }

    @Test
    void removeSongFromPlaylistUpdatesStorageAndView() {
        playlistDao.savePlaylist("arjun",
                new Playlist("pl-1", "Road Trip", Arrays.asList(songA, songB)));

        interactor.removeSongFromPlaylist("pl-1", songA.getSpotifyId());

        assertNull(presenter.lastError);
        assertEquals(1, playlistDao.getPlaylistById("arjun", "pl-1").getSongs().size());
        assertEquals(songB.getSpotifyId(),
                presenter.lastTracks.getSongs().get(0).getSpotifyId());
    }

    @Test
    void removeSongFromLikedSongsFails() {
        interactor.removeSongFromPlaylist(
                LibraryInputBoundary.LIKED_SONGS_ID, songA.getSpotifyId());
        assertNotNull(presenter.lastError);
    }

    @Test
    void deletePlaylistRemovesPlaylistAndClearsTracks() {
        playlistDao.savePlaylist("arjun",
                new Playlist("pl-1", "Temp", Collections.singletonList(songA)));

        interactor.deletePlaylist("pl-1");

        assertNull(presenter.lastError);
        assertTrue(playlistDao.getPlaylists("arjun").isEmpty());
        assertTrue(presenter.lastTracks.getSongs().isEmpty());
        assertEquals("", presenter.lastTracks.getPlaylistId());
    }

    @Test
    void deleteLikedSongsFails() {
        interactor.deletePlaylist(LibraryInputBoundary.LIKED_SONGS_ID);
        assertNotNull(presenter.lastError);
    }

    @Test
    void actionsFailWhenNoUserLoggedIn() {
        currentUserDao.userId = null;

        interactor.loadLibrary();
        assertNotNull(presenter.lastError);

        presenter.reset();
        interactor.createPlaylist("Anything");
        assertNotNull(presenter.lastError);
    }

    private static final class FakeCurrentUserDao implements CurrentUserDataAccessInterface {
        private String userId;

        private FakeCurrentUserDao(String userId) {
            this.userId = userId;
        }

        @Override
        public String getCurrentUserId() {
            return userId;
        }
    }

    private static final class FakeLikedSongsDao implements LikedSongsDataAccessInterface {
        private final List<Song> songs;

        private FakeLikedSongsDao(List<Song> songs) {
            this.songs = songs;
        }

        @Override
        public List<Song> getLikedSongs(String userId) {
            return songs;
        }
    }

    private static final class InMemoryLibraryPlaylistDao
            implements LibraryPlaylistDataAccessInterface {

        private final Map<String, List<Playlist>> store = new HashMap<>();

        @Override
        public List<Playlist> getPlaylists(String userId) {
            final List<Playlist> list = store.get(userId);
            return list == null ? Collections.<Playlist>emptyList() : new ArrayList<>(list);
        }

        @Override
        public Playlist getPlaylistById(String userId, String playlistId) {
            for (Playlist playlist : getPlaylists(userId)) {
                if (playlist.getId().equals(playlistId)) {
                    return playlist;
                }
            }
            return null;
        }

        @Override
        public void savePlaylist(String userId, Playlist playlist) {
            List<Playlist> list = store.get(userId);
            if (list == null) {
                list = new ArrayList<>();
                store.put(userId, list);
            }
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).getId().equals(playlist.getId())) {
                    list.set(i, playlist);
                    return;
                }
            }
            list.add(playlist);
        }

        @Override
        public boolean deletePlaylist(String userId, String playlistId) {
            final List<Playlist> list = store.get(userId);
            if (list == null) {
                return false;
            }
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).getId().equals(playlistId)) {
                    list.remove(i);
                    return true;
                }
            }
            return false;
        }
    }

    @Test
    void createPlaylistWithSongsDeduplicatesAndOpens() {
        interactor.createPlaylistWithSongs("Curated Mix", Arrays.asList(songA, songB, songA));

        assertNull(presenter.lastError);
        assertEquals(1, playlistDao.getPlaylists("arjun").size());
        assertEquals(2, presenter.lastTracks.getSongs().size());
    }

    @Test
    void addAndRemoveMultipleSongsWorks() {
        playlistDao.savePlaylist("arjun",
                new Playlist("pl-1", "Batch", Collections.singletonList(songA)));

        interactor.addSongsToPlaylist("pl-1", Arrays.asList(songA, songB));
        assertNull(presenter.lastError);
        assertEquals(2, playlistDao.getPlaylistById("arjun", "pl-1").getSongs().size());

        presenter.reset();
        interactor.removeSongsFromPlaylist("pl-1",
                Arrays.asList(songA.getSpotifyId(), songB.getSpotifyId()));
        assertNull(presenter.lastError);
        assertTrue(playlistDao.getPlaylistById("arjun", "pl-1").getSongs().isEmpty());
    }

    private static final class RecordingLibraryPresenter implements LibraryOutputBoundary {
        private LibraryOutputData lastLibrary;
        private PlaylistTracksOutputData lastTracks;
        private String lastError;

        @Override
        public void presentLibrary(LibraryOutputData outputData) {
            this.lastLibrary = outputData;
        }

        @Override
        public void presentPlaylistTracks(PlaylistTracksOutputData outputData) {
            this.lastTracks = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.lastError = errorMessage;
        }

        private void reset() {
            this.lastLibrary = null;
            this.lastTracks = null;
            this.lastError = null;
        }
    }
}