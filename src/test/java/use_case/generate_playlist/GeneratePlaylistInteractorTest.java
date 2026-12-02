package use_case.generate_playlist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import entity.AudioFeatures;
import entity.Playlist;
import entity.Song;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import use_case.common.CurrentUserDataAccessInterface;
import use_case.generate_playlist.scoring.AudioVectorScorer;
import use_case.generate_playlist.scoring.CompositeSimilarityScorer;
import use_case.generate_playlist.scoring.EraProximityScorer;
import use_case.generate_playlist.scoring.GenreJaccardScorer;
import use_case.generate_playlist.scoring.KMeansClusterer;

class GeneratePlaylistInteractorTest {

    private static CompositeSimilarityScorer buildDefaultScorer() {
        final CompositeSimilarityScorer composite = new CompositeSimilarityScorer();
        composite.addScorer(new AudioVectorScorer(), 0.60);
        composite.addScorer(new GenreJaccardScorer(), 0.25);
        composite.addScorer(new EraProximityScorer(), 0.15);
        return composite;
    }

    private static Song makeSong(String id, String title, String artist,
                                 String genre, int year) {
        final List<String> genres = genre.isEmpty()
                ? Collections.emptyList()
                : Collections.singletonList(genre);
        return new Song(
                id,
                title,
                Collections.singletonList(artist),
                Collections.singletonList("artist_" + artist),
                "Album",
                genres,
                year,
                "");
    }

    private static AudioFeatures upbeatFeatures(String id) {
        return new AudioFeatures(
                id, 0.10, 0.85, 0.90, 0.05, 0.20, -5.0, 0.10, 125.0, 0.85);
    }

    private static AudioFeatures mellowAcousticFeatures(String id) {
        return new AudioFeatures(
                id, 0.90, 0.25, 0.18, 0.75, 0.10, -24.0, 0.05, 75.0, 0.22);
    }

    private static List<Song> sampleLikedSongs() {
        return Arrays.asList(
                makeSong("liked1", "Pulse", "Artist A", "synthpop", 2022),
                makeSong("liked2", "Neon", "Artist B", "synthpop", 2023),
                makeSong("liked3", "Glow", "Artist C", "electronic", 2021)
        );
    }

    @Test
    void successGeneratesRankedDiversePlaylistAndPersists() {
        final List<Song> liked = sampleLikedSongs();
        final List<Song> candidates = Arrays.asList(
                // Duplicate of liked song: must be excluded.
                makeSong("liked1", "Pulse", "Artist A", "synthpop", 2022),
                // 3 strong matches by Artist X: diversity cap (max 2) must limit Artist X.
                makeSong("cand1", "Synth One", "Artist X", "synthpop", 2022),
                makeSong("cand2", "Synth Two", "Artist X", "synthpop", 2022),
                makeSong("cand3", "Synth Three", "Artist X", "synthpop", 2022),
                // Strong match by Artist Y: should beat Artist X's 3rd song and weak folk track.
                makeSong("cand4", "Starlight", "Artist Y", "synthpop", 2023),
                // Weak sonic, genre, and era match.
                makeSong("cand5", "Quiet Folk", "Artist Z", "folk", 1985)
        );

        final Map<String, AudioFeatures> features = new HashMap<>();
        features.put("liked1", upbeatFeatures("liked1"));
        features.put("liked2", upbeatFeatures("liked2"));
        features.put("liked3", upbeatFeatures("liked3"));
        features.put("cand1", upbeatFeatures("cand1"));
        features.put("cand2", upbeatFeatures("cand2"));
        features.put("cand3", upbeatFeatures("cand3"));
        features.put("cand4", upbeatFeatures("cand4"));
        features.put("cand5", mellowAcousticFeatures("cand5"));

        final FakePlaylistDao playlistDao = new FakePlaylistDao();
        final CapturingPresenter presenter = new CapturingPresenter();

        final GeneratePlaylistInteractor interactor = new GeneratePlaylistInteractor(
                new FakeCurrentUserDao("user-1"),
                new FakeLikedSongsDao(liked),
                new FakeCandidateDao(candidates),
                new FakeAudioFeatureDao(features),
                playlistDao,
                buildDefaultScorer(),
                new KMeansClusterer(),
                presenter
        );

        interactor.execute(new GeneratePlaylistInputData("Late Night Mix", "", "", 3));

        assertNotNull(presenter.successData);
        final Playlist result = presenter.successData.getPlaylist();
        assertEquals("Late Night Mix", result.getName());
        assertEquals(3, result.size());
        assertFalse(result.containsTrackId("liked1"));
        assertTrue(result.containsTrackId("cand4"));
        assertFalse(result.containsTrackId("cand5"));

        int artistXCount = 0;
        for (Song song : result.getSongs()) {
            if ("Artist X".equals(song.getArtists().get(0))) {
                artistXCount++;
            }
        }
        assertTrue(artistXCount <= 2);

        for (RecommendedSong rec : presenter.successData.getRecommendations()) {
            assertTrue(rec.getMatchPercentage() > 0);
            assertFalse(rec.getExplanation().isEmpty());
        }
        assertEquals(1, playlistDao.getPlaylists("user-1").size());
    }

    @Test
    void successModelsMultipleTasteClusters() {
        // 4 upbeat electronic + 4 mellow acoustic songs -> triggers 2 K-Means clusters.
        final List<Song> liked = Arrays.asList(
                makeSong("e1", "Club 1", "DJ 1", "electronic", 2022),
                makeSong("e2", "Club 2", "DJ 2", "electronic", 2022),
                makeSong("e3", "Club 3", "DJ 3", "electronic", 2022),
                makeSong("e4", "Club 4", "DJ 4", "electronic", 2022),
                makeSong("f1", "Woods 1", "Folk 1", "acoustic folk", 2022),
                makeSong("f2", "Woods 2", "Folk 2", "acoustic folk", 2022),
                makeSong("f3", "Woods 3", "Folk 3", "acoustic folk", 2022),
                makeSong("f4", "Woods 4", "Folk 4", "acoustic folk", 2022)
        );
        final List<Song> candidates = Arrays.asList(
                makeSong("c_elec", "New Club", "DJ 5", "electronic", 2022),
                makeSong("c_folk", "New Woods", "Folk 5", "acoustic folk", 2022)
        );

        final Map<String, AudioFeatures> features = new HashMap<>();
        for (String id : Arrays.asList("e1", "e2", "e3", "e4", "c_elec")) {
            features.put(id, upbeatFeatures(id));
        }
        for (String id : Arrays.asList("f1", "f2", "f3", "f4", "c_folk")) {
            features.put(id, mellowAcousticFeatures(id));
        }

        final CapturingPresenter presenter = new CapturingPresenter();
        final GeneratePlaylistInteractor interactor = new GeneratePlaylistInteractor(
                new FakeCurrentUserDao("user-1"),
                new FakeLikedSongsDao(liked),
                new FakeCandidateDao(candidates),
                new FakeAudioFeatureDao(features),
                new FakePlaylistDao(),
                buildDefaultScorer(),
                new KMeansClusterer(),
                presenter
        );

        interactor.execute(new GeneratePlaylistInputData("Dual Taste", "", "", 2));

        assertNotNull(presenter.successData);
        assertEquals(2, presenter.successData.getRecommendations().size());
        // Both candidates should score high (> 85%) against their respective cluster.
        for (RecommendedSong rec : presenter.successData.getRecommendations()) {
            assertTrue(rec.getMatchPercentage() >= 85);
        }
    }

    @Test
    void successAppliesFiltersAndFallsBackWhenAudioFeaturesUnavailable() {
        final List<Song> liked = sampleLikedSongs();
        final List<Song> candidates = Arrays.asList(
                makeSong("cand1", "Electro Beat", "Daft Clone", "electronic", 2022),
                makeSong("cand2", "Synth Wave", "Other Band", "synthpop", 2022)
        );

        final CapturingPresenter presenter = new CapturingPresenter();
        final GeneratePlaylistInteractor interactor = new GeneratePlaylistInteractor(
                new FakeCurrentUserDao("user-1"),
                new FakeLikedSongsDao(liked),
                new FakeCandidateDao(candidates),
                // Empty audio features forces Composite scorer to fall back to genre + era.
                new FakeAudioFeatureDao(new HashMap<String, AudioFeatures>()),
                new FakePlaylistDao(),
                buildDefaultScorer(),
                new KMeansClusterer(),
                presenter
        );

        interactor.execute(new GeneratePlaylistInputData("", "electronic", "Daft", 10));

        assertNotNull(presenter.successData);
        assertEquals("Personalized Mix", presenter.successData.getPlaylist().getName());
        assertEquals("electronic", presenter.successData.getAppliedGenreFilter());
        assertEquals("Daft", presenter.successData.getAppliedArtistFilter());
        assertEquals(1, presenter.successData.getPlaylist().size());
        assertEquals("cand1", presenter.successData.getPlaylist().getSongs().get(0).getSpotifyId());
    }

    @Test
    void failureWhenUserNotLoggedIn() {
        final CapturingPresenter presenter = new CapturingPresenter();
        final GeneratePlaylistInteractor interactor = new GeneratePlaylistInteractor(
                new FakeCurrentUserDao(null),
                new FakeLikedSongsDao(sampleLikedSongs()),
                new FakeCandidateDao(new ArrayList<Song>()),
                new FakeAudioFeatureDao(new HashMap<String, AudioFeatures>()),
                new FakePlaylistDao(),
                buildDefaultScorer(),
                new KMeansClusterer(),
                presenter
        );

        interactor.execute(new GeneratePlaylistInputData("Mix", "", "", 10));

        assertNotNull(presenter.errorMessage);
        assertTrue(presenter.errorMessage.toLowerCase().contains("log in"));
    }

    @Test
    void failureExtension2aWhenNoLikedSongsImported() {
        final CapturingPresenter presenter = new CapturingPresenter();
        final GeneratePlaylistInteractor interactor = new GeneratePlaylistInteractor(
                new FakeCurrentUserDao("user-1"),
                new FakeLikedSongsDao(new ArrayList<Song>()),
                new FakeCandidateDao(new ArrayList<Song>()),
                new FakeAudioFeatureDao(new HashMap<String, AudioFeatures>()),
                new FakePlaylistDao(),
                buildDefaultScorer(),
                new KMeansClusterer(),
                presenter
        );

        interactor.execute(new GeneratePlaylistInputData("Mix", "", "", 10));

        assertNotNull(presenter.errorMessage);
        assertTrue(presenter.errorMessage.toLowerCase().contains("import"));
    }

    @Test
    void failureExtension3aWhenTooFewLikedSongs() {
        final List<Song> tooFew = Arrays.asList(
                makeSong("liked1", "Pulse", "Artist A", "synthpop", 2022),
                makeSong("liked2", "Neon", "Artist B", "synthpop", 2023)
        );
        final CapturingPresenter presenter = new CapturingPresenter();
        final GeneratePlaylistInteractor interactor = new GeneratePlaylistInteractor(
                new FakeCurrentUserDao("user-1"),
                new FakeLikedSongsDao(tooFew),
                new FakeCandidateDao(new ArrayList<Song>()),
                new FakeAudioFeatureDao(new HashMap<String, AudioFeatures>()),
                new FakePlaylistDao(),
                buildDefaultScorer(),
                new KMeansClusterer(),
                presenter
        );

        interactor.execute(new GeneratePlaylistInputData("Mix", "", "", 10));

        assertNotNull(presenter.errorMessage);
        assertTrue(presenter.errorMessage.contains(
                String.valueOf(GeneratePlaylistInteractor.MIN_LIKED_SONGS)));
    }

    @Test
    void failureExtension3aWhenLikedSongsHaveNoUsableMetadata() {
        final List<Song> bareLiked = Arrays.asList(
                makeSong("b1", "Track 1", "Artist A", "", 0),
                makeSong("b2", "Track 2", "Artist B", "", 0),
                makeSong("b3", "Track 3", "Artist C", "", 0)
        );
        final CapturingPresenter presenter = new CapturingPresenter();
        final GeneratePlaylistInteractor interactor = new GeneratePlaylistInteractor(
                new FakeCurrentUserDao("user-1"),
                new FakeLikedSongsDao(bareLiked),
                new FakeCandidateDao(new ArrayList<Song>()),
                new FakeAudioFeatureDao(new HashMap<String, AudioFeatures>()),
                new FakePlaylistDao(),
                buildDefaultScorer(),
                new KMeansClusterer(),
                presenter
        );

        interactor.execute(new GeneratePlaylistInputData("Mix", "", "", 10));

        assertNotNull(presenter.errorMessage);
        assertTrue(presenter.errorMessage.toLowerCase().contains("insufficient"));
    }

    @Test
    void failureExtension4aWhenNoNewCandidatesFound() {
        final List<Song> liked = sampleLikedSongs();
        final CapturingPresenter presenter = new CapturingPresenter();
        final GeneratePlaylistInteractor interactor = new GeneratePlaylistInteractor(
                new FakeCurrentUserDao("user-1"),
                new FakeLikedSongsDao(liked),
                // Returning only tracks already in liked songs yields 0 unique candidates.
                new FakeCandidateDao(liked),
                new FakeAudioFeatureDao(new HashMap<String, AudioFeatures>()),
                new FakePlaylistDao(),
                buildDefaultScorer(),
                new KMeansClusterer(),
                presenter
        );

        interactor.execute(new GeneratePlaylistInputData("Mix", "", "", 10));

        assertNotNull(presenter.errorMessage);
        assertTrue(presenter.errorMessage.toLowerCase().contains("no suitable recommendations"));
    }

    @Test
    void failureExtension7aWhenFiltersProduceNoMatches() {
        final List<Song> liked = sampleLikedSongs();
        final List<Song> candidates = Collections.singletonList(
                makeSong("cand1", "Synth Song", "Synth Artist", "synthpop", 2022)
        );

        final CapturingPresenter presenter = new CapturingPresenter();
        final GeneratePlaylistInteractor interactor = new GeneratePlaylistInteractor(
                new FakeCurrentUserDao("user-1"),
                new FakeLikedSongsDao(liked),
                new FakeCandidateDao(candidates),
                new FakeAudioFeatureDao(new HashMap<String, AudioFeatures>()),
                new FakePlaylistDao(),
                buildDefaultScorer(),
                new KMeansClusterer(),
                presenter
        );

        interactor.execute(new GeneratePlaylistInputData("Mix", "death metal", "", 10));

        assertNotNull(presenter.errorMessage);
        assertTrue(presenter.errorMessage.toLowerCase().contains("filters"));
    }

    private static final class CapturingPresenter implements GeneratePlaylistOutputBoundary {
        private GeneratePlaylistOutputData successData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(GeneratePlaylistOutputData outputData) {
            if (errorMessage != null) {
                fail("Unexpected success after failure");
            }
            this.successData = outputData;
        }

        @Override
        public void prepareFailView(String error) {
            if (successData != null) {
                fail("Unexpected failure after success");
            }
            this.errorMessage = error;
        }
    }

    private static final class FakeCurrentUserDao implements CurrentUserDataAccessInterface {
        private final String userId;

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

    private static final class FakeCandidateDao implements CandidateSongDataAccessInterface {
        private final List<Song> candidates;

        private FakeCandidateDao(List<Song> candidates) {
            this.candidates = candidates;
        }

        @Override
        public List<Song> fetchCandidates(List<String> seedGenres,
                                          List<String> seedArtists,
                                          int minYear,
                                          int maxYear,
                                          int limit) {
            return candidates;
        }
    }

    private static final class FakeAudioFeatureDao implements AudioFeatureDataAccessInterface {
        private final Map<String, AudioFeatures> featureMap;

        private FakeAudioFeatureDao(Map<String, AudioFeatures> featureMap) {
            this.featureMap = featureMap;
        }

        @Override
        public Map<String, AudioFeatures> getAudioFeatures(List<String> spotifyIds) {
            return featureMap;
        }
    }

    private static final class FakePlaylistDao implements PlaylistDataAccessInterface {
        private final Map<String, List<Playlist>> store = new HashMap<>();

        @Override
        public void savePlaylist(String userId, Playlist playlist) {
            store.computeIfAbsent(userId, k -> new ArrayList<Playlist>()).add(playlist);
        }

        @Override
        public List<Playlist> getPlaylists(String userId) {
            final List<Playlist> saved = store.get(userId);
            return saved == null ? Collections.<Playlist>emptyList() : saved;
        }
    }
}