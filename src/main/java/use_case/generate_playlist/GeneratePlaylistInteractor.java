package use_case.generate_playlist;

import entity.AudioFeatures;
import entity.Playlist;
import entity.Song;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import use_case.common.CurrentUserDataAccessInterface;
import use_case.generate_playlist.scoring.AudioVectorScorer;
import use_case.generate_playlist.scoring.KMeansClusterer;
import use_case.generate_playlist.scoring.ScoreResult;
import use_case.generate_playlist.scoring.SimilarityScorer;
import use_case.generate_playlist.scoring.TasteProfile;

/**
 * Interactor for Use Case 5: Generate Personalized Playlist.
 * Builds a multi-cluster TasteProfile from the user's liked songs, scores
 * unplayed candidates via a Composite {@link SimilarityScorer}, applies
 * user filters and MMR diversity re-ranking, and persists the resulting playlist.
 */
public class GeneratePlaylistInteractor implements GeneratePlaylistInputBoundary {

    public static final int MIN_LIKED_SONGS = 3;
    private static final int DEFAULT_PLAYLIST_SIZE = 15;
    private static final int CANDIDATE_POOL_MULTIPLIER = 3;
    private static final int MAX_CANDIDATE_FETCH = 60;
    private static final int MAX_CLUSTERS = 3;
    private static final int MAX_SONGS_PER_ARTIST = 2;
    private static final double MMR_LAMBDA = 0.75;
    private static final int ERA_WINDOW_PADDING = 8;

    private final CurrentUserDataAccessInterface currentUserDataAccess;
    private final LikedSongsDataAccessInterface likedSongsDataAccess;
    private final CandidateSongDataAccessInterface candidateSongDataAccess;
    private final AudioFeatureDataAccessInterface audioFeatureDataAccess;
    private final PlaylistDataAccessInterface playlistDataAccess;
    private final SimilarityScorer similarityScorer;
    private final KMeansClusterer clusterer;
    private final GeneratePlaylistOutputBoundary presenter;

    /**
     * Constructs a GeneratePlaylistInteractor with all required gateways and domain services.
     *
     * @param currentUserDataAccess   provides the logged-in username
     * @param likedSongsDataAccess    provides the user's imported liked songs
     * @param candidateSongDataAccess fetches unplayed candidate songs
     * @param audioFeatureDataAccess  fetches 9-D audio features (e.g., ReccoBeats + cache)
     * @param playlistDataAccess      persists generated playlists
     * @param similarityScorer        Composite scorer combining audio, genre, and era signals
     * @param clusterer               K-Means clusterer for multi-taste modeling
     * @param presenter               output boundary for updating the view model
     */
    public GeneratePlaylistInteractor(CurrentUserDataAccessInterface currentUserDataAccess,
                                      LikedSongsDataAccessInterface likedSongsDataAccess,
                                      CandidateSongDataAccessInterface candidateSongDataAccess,
                                      AudioFeatureDataAccessInterface audioFeatureDataAccess,
                                      PlaylistDataAccessInterface playlistDataAccess,
                                      SimilarityScorer similarityScorer,
                                      KMeansClusterer clusterer,
                                      GeneratePlaylistOutputBoundary presenter) {
        this.currentUserDataAccess = currentUserDataAccess;
        this.likedSongsDataAccess = likedSongsDataAccess;
        this.candidateSongDataAccess = candidateSongDataAccess;
        this.audioFeatureDataAccess = audioFeatureDataAccess;
        this.playlistDataAccess = playlistDataAccess;
        this.similarityScorer = similarityScorer;
        this.clusterer = clusterer;
        this.presenter = presenter;
    }

    @Override
    public void execute(GeneratePlaylistInputData inputData) {
        final String userId = currentUserDataAccess.getCurrentUserId();
        if (userId == null || userId.trim().isEmpty()) {
            presenter.prepareFailView("Please log in before generating a personalized playlist.");
            return;
        }

        final List<Song> likedSongs = inputData.getSeedSongs().isEmpty()
                ? likedSongsDataAccess.getLikedSongs(userId)
                : inputData.getSeedSongs();

        // Extension 2a: User has not imported their liked songs.
        if (likedSongs == null || likedSongs.isEmpty()) {
            presenter.prepareFailView(
                    "No liked songs found. Please import your Spotify library first.");
            return;
        }

        // Extension 3a: Insufficient song data to build a taste profile.
        if (likedSongs.size() < MIN_LIKED_SONGS) {
            presenter.prepareFailView(
                    "Not enough songs to determine your preferences. "
                            + "Please import at least " + MIN_LIKED_SONGS + " liked songs.");
            return;
        }

        final Map<String, AudioFeatures> likedFeatures = fetchFeaturesSafely(likedSongs);
        final TasteProfile tasteProfile = buildTasteProfile(likedSongs, likedFeatures);

        if (tasteProfile.getAudioCentroids().isEmpty()
                && tasteProfile.getGenreCounts().isEmpty()
                && tasteProfile.getAverageReleaseYear() <= 0.0) {
            presenter.prepareFailView(
                    "Insufficient audio and genre information on your liked songs "
                            + "to determine preferences. Please add more songs.");
            return;
        }

        final int targetSize = inputData.getPlaylistSize() > 0
                ? inputData.getPlaylistSize()
                : DEFAULT_PLAYLIST_SIZE;

        final List<Song> rawCandidates = fetchCandidatesForProfile(
                likedSongs, tasteProfile, inputData, targetSize);
        final List<Song> uniqueCandidates = deduplicateCandidates(rawCandidates, likedSongs);

        // Extension 4a: No suitable candidate recommendations found.
        if (uniqueCandidates.isEmpty()) {
            presenter.prepareFailView(
                    "No suitable recommendations were found. "
                            + "Try modifying your preferences or importing more songs.");
            return;
        }

        final Map<String, AudioFeatures> candidateFeatures =
                fetchFeaturesSafely(uniqueCandidates);
        final List<ScoredCandidate> scored =
                scoreCandidates(uniqueCandidates, candidateFeatures, tasteProfile);

        if (scored.isEmpty()) {
            presenter.prepareFailView(
                    "No suitable recommendations could be scored for your library. "
                            + "Try modifying your preferences.");
            return;
        }

        final List<ScoredCandidate> filtered = applyFilters(
                scored, inputData.getGenreFilter(), inputData.getArtistFilter());

        // Extension 7a: Selected genre/artist filters produce no matching songs.
        if (filtered.isEmpty()) {
            presenter.prepareFailView(
                    "No recommended songs match your selected filters. "
                            + "Try broadening or clearing your genre/artist filters.");
            return;
        }

        final List<ScoredCandidate> selected =
                selectWithMmrDiversity(filtered, candidateFeatures, targetSize);

        final List<Song> playlistSongs = new ArrayList<>();
        final List<RecommendedSong> recommendedSongs = new ArrayList<>();
        for (ScoredCandidate item : selected) {
            playlistSongs.add(item.song);
            recommendedSongs.add(new RecommendedSong(
                    item.song, item.result.getScore(), item.result.getExplanation()));
        }

        final String playlistName = inputData.getPlaylistName().isEmpty()
                ? "Personalized Mix"
                : inputData.getPlaylistName();
        final Playlist generatedPlaylist = new Playlist(playlistName, playlistSongs);

        playlistDataAccess.savePlaylist(userId, generatedPlaylist);

        presenter.prepareSuccessView(new GeneratePlaylistOutputData(
                generatedPlaylist,
                recommendedSongs,
                inputData.getGenreFilter(),
                inputData.getArtistFilter()));
    }

    private Map<String, AudioFeatures> fetchFeaturesSafely(List<Song> songs) {
        final List<String> ids = new ArrayList<>();
        for (Song song : songs) {
            ids.add(song.getSpotifyId());
        }
        final Map<String, AudioFeatures> result = audioFeatureDataAccess.getAudioFeatures(ids);
        return result == null ? Collections.<String, AudioFeatures>emptyMap() : result;
    }

    private TasteProfile buildTasteProfile(List<Song> likedSongs,
                                           Map<String, AudioFeatures> likedFeatures) {
        final List<double[]> vectors = new ArrayList<>();
        final Map<String, Integer> genreCounts = new HashMap<>();
        int yearSum = 0;
        int yearCount = 0;

        for (Song song : likedSongs) {
            final AudioFeatures features = likedFeatures.get(song.getSpotifyId());
            if (features != null) {
                vectors.add(features.toNormalizedVector());
            }
            for (String genre : song.getGenres()) {
                if (genre != null && !genre.trim().isEmpty()) {
                    final String normalized = genre.trim().toLowerCase();
                    genreCounts.put(normalized, genreCounts.getOrDefault(normalized, 0) + 1);
                }
            }
            if (song.getReleaseYear() > 0) {
                yearSum += song.getReleaseYear();
                yearCount++;
            }
        }

        final int k = Math.min(MAX_CLUSTERS, Math.max(1, vectors.size() / 4));
        final List<double[]> centroids = clusterer.cluster(vectors, k);
        final double averageYear = yearCount > 0 ? (double) yearSum / yearCount : 0.0;

        return new TasteProfile(centroids, genreCounts, averageYear);
    }

    private List<Song> fetchCandidatesForProfile(List<Song> likedSongs,
                                                 TasteProfile tasteProfile,
                                                 GeneratePlaylistInputData inputData,
                                                 int targetSize) {
        final List<String> seedGenres = extractTopKeys(tasteProfile.getGenreCounts(), 3);
        if (!inputData.getGenreFilter().isEmpty()
                && !seedGenres.contains(inputData.getGenreFilter().toLowerCase())) {
            seedGenres.add(0, inputData.getGenreFilter().toLowerCase());
        }

        final Map<String, Integer> artistCounts = new HashMap<>();
        for (Song song : likedSongs) {
            for (String artist : song.getArtists()) {
                artistCounts.put(artist, artistCounts.getOrDefault(artist, 0) + 1);
            }
        }
        final List<String> seedArtists = extractTopKeys(artistCounts, 3);
        if (!inputData.getArtistFilter().isEmpty()) {
            seedArtists.add(0, inputData.getArtistFilter());
        }

        final int avgYear = (int) Math.round(tasteProfile.getAverageReleaseYear());
        final int minYear = avgYear > 0 ? Math.max(1950, avgYear - ERA_WINDOW_PADDING) : 0;
        final int maxYear = avgYear > 0 ? avgYear + ERA_WINDOW_PADDING : 0;
        final int fetchLimit = Math.min(MAX_CANDIDATE_FETCH, targetSize * CANDIDATE_POOL_MULTIPLIER);

        final List<Song> fetched = candidateSongDataAccess.fetchCandidates(
                seedGenres, seedArtists, minYear, maxYear, fetchLimit);
        return fetched == null ? Collections.<Song>emptyList() : fetched;
    }

    private List<String> extractTopKeys(final Map<String, Integer> counts, int limit) {
        final List<String> keys = new ArrayList<>(counts.keySet());
        keys.sort(new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                return Integer.compare(counts.get(b), counts.get(a));
            }
        });
        return new ArrayList<>(keys.subList(0, Math.min(limit, keys.size())));
    }
    private List<Song> deduplicateCandidates(List<Song> candidates, List<Song> seedSongs) {
        final Set<String> seenIds = new HashSet<>();
        final Set<String> seenIsrcs = new HashSet<>();
        final Set<String> seenTitleArtists = new HashSet<>();

        for (Song seed : seedSongs) {
            seenIds.add(seed.getSpotifyId());
            if (!seed.getIsrc().isEmpty()) {
                seenIsrcs.add(seed.getIsrc().toUpperCase());
            }
            seenTitleArtists.add(normalizeTitleArtistKey(seed));
        }

        final List<Song> unique = new ArrayList<>();
        for (Song candidate : candidates) {
            if (candidate == null) {
                continue;
            }
            final String id = candidate.getSpotifyId();
            final String isrc = candidate.getIsrc().toUpperCase();
            final String titleArtistKey = normalizeTitleArtistKey(candidate);

            final boolean duplicateId = !seenIds.add(id);
            final boolean duplicateIsrc = !isrc.isEmpty() && !seenIsrcs.add(isrc);
            final boolean duplicateTitleArtist = !seenTitleArtists.add(titleArtistKey);

            if (!duplicateId && !duplicateIsrc && !duplicateTitleArtist) {
                unique.add(candidate);
            }
        }
        return unique;
    }

    private String normalizeTitleArtistKey(Song song) {
        String title = song.getTitle().toLowerCase();
        title = title.replaceAll("\\([^)]*\\)", "");
        title = title.replaceAll("\\[[^\\]]*\\]", "");
        final int dashIdx = title.indexOf(" - ");
        if (dashIdx > 0) {
            title = title.substring(0, dashIdx);
        }
        title = title.replaceAll("[^a-z0-9]", "");

        final String primaryArtist = song.getArtists().isEmpty()
                ? ""
                : song.getArtists().get(0).toLowerCase().replaceAll("[^a-z0-9]", "");
        return title + "|" + primaryArtist;
    }

    private List<ScoredCandidate> scoreCandidates(List<Song> candidates,
                                                  Map<String, AudioFeatures> candidateFeatures,
                                                  TasteProfile tasteProfile) {
        final List<ScoredCandidate> scored = new ArrayList<>();
        for (Song candidate : candidates) {
            final AudioFeatures features = candidateFeatures.get(candidate.getSpotifyId());
            final ScoreResult result = similarityScorer.score(candidate, features, tasteProfile);
            if (result.isAvailable()) {
                scored.add(new ScoredCandidate(candidate, result));
            }
        }
        Collections.sort(scored, new Comparator<ScoredCandidate>() {
            @Override
            public int compare(ScoredCandidate a, ScoredCandidate b) {
                return Double.compare(b.result.getScore(), a.result.getScore());
            }
        });
        return scored;
    }

    private List<ScoredCandidate> applyFilters(List<ScoredCandidate> scored,
                                               String genreFilter,
                                               String artistFilter) {
        final String normGenre = genreFilter.toLowerCase();
        final String normArtist = artistFilter.toLowerCase();
        final List<ScoredCandidate> filtered = new ArrayList<>();

        for (ScoredCandidate item : scored) {
            if (!normGenre.isEmpty() && !matchesGenre(item.song, normGenre)) {
                continue;
            }
            if (!normArtist.isEmpty() && !matchesArtist(item.song, normArtist)) {
                continue;
            }
            filtered.add(item);
        }
        return filtered;
    }

    private boolean matchesGenre(Song song, String normGenre) {
        for (String genre : song.getGenres()) {
            if (genre != null && genre.toLowerCase().contains(normGenre)) {
                return true;
            }
        }
        return false;
    }

    private boolean matchesArtist(Song song, String normArtist) {
        for (String artist : song.getArtists()) {
            if (artist != null && artist.toLowerCase().contains(normArtist)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Re-ranks candidates using Maximal Marginal Relevance (MMR) plus an artist cap
     * so the playlist stays relevant without repeating the same artist or sound.
     */
    private List<ScoredCandidate> selectWithMmrDiversity(
            List<ScoredCandidate> pool,
            Map<String, AudioFeatures> featureMap,
            int targetSize) {
        final List<ScoredCandidate> remaining = new ArrayList<>(pool);
        final List<ScoredCandidate> selected = new ArrayList<>();
        final Map<String, Integer> artistCounts = new HashMap<>();

        while (!remaining.isEmpty() && selected.size() < targetSize) {
            int bestIndex = -1;
            double bestMmr = -Double.MAX_VALUE;

            for (int i = 0; i < remaining.size(); i++) {
                final ScoredCandidate candidate = remaining.get(i);
                final String primaryArtist = candidate.song.getArtists().get(0).toLowerCase();
                final int count = artistCounts.getOrDefault(primaryArtist, 0);

                // Respect artist cap unless every remaining candidate violates it.
                if (count >= MAX_SONGS_PER_ARTIST && hasAlternativeArtist(remaining, artistCounts)) {
                    continue;
                }

                final double relevance = candidate.result.getScore();
                final double maxRedundancy = computeMaxRedundancy(candidate, selected, featureMap);
                final double mmrScore =
                        MMR_LAMBDA * relevance - (1.0 - MMR_LAMBDA) * maxRedundancy;

                if (mmrScore > bestMmr) {
                    bestMmr = mmrScore;
                    bestIndex = i;
                }
            }

            if (bestIndex < 0) {
                break;
            }
            final ScoredCandidate chosen = remaining.remove(bestIndex);
            selected.add(chosen);
            final String primaryArtist = chosen.song.getArtists().get(0).toLowerCase();
            artistCounts.put(primaryArtist, artistCounts.getOrDefault(primaryArtist, 0) + 1);
        }
        return selected;
    }

    private boolean hasAlternativeArtist(List<ScoredCandidate> remaining,
                                         Map<String, Integer> artistCounts) {
        for (ScoredCandidate candidate : remaining) {
            final String primary = candidate.song.getArtists().get(0).toLowerCase();
            if (artistCounts.getOrDefault(primary, 0) < MAX_SONGS_PER_ARTIST) {
                return true;
            }
        }
        return false;
    }

    private double computeMaxRedundancy(ScoredCandidate candidate,
                                        List<ScoredCandidate> selected,
                                        Map<String, AudioFeatures> featureMap) {
        if (selected.isEmpty()) {
            return 0.0;
        }
        final AudioFeatures candFeatures = featureMap.get(candidate.song.getSpotifyId());
        final String candArtist = candidate.song.getArtists().get(0).toLowerCase();
        double maxSim = 0.0;

        for (ScoredCandidate existing : selected) {
            double sim = 0.0;
            final AudioFeatures existFeatures = featureMap.get(existing.song.getSpotifyId());
            if (candFeatures != null && existFeatures != null) {
                sim = AudioVectorScorer.vectorSimilarity(
                        candFeatures.toNormalizedVector(),
                        existFeatures.toNormalizedVector());
            } else if (candArtist.equals(existing.song.getArtists().get(0).toLowerCase())) {
                sim = 0.85;
            }
            if (sim > maxSim) {
                maxSim = sim;
            }
        }
        return maxSim;
    }

    private static final class ScoredCandidate {
        private final Song song;
        private final ScoreResult result;

        private ScoredCandidate(Song song, ScoreResult result) {
            this.song = song;
            this.result = result;
        }
    }
}