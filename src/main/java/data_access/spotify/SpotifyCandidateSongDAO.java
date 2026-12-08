package data_access.spotify;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import entity.Song;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import javax.net.ssl.HttpsURLConnection;
import use_case.generate_playlist.CandidateSongDataAccessInterface;

/**
 * Fetches playable candidate songs from the Spotify Web API's Search endpoint
 * using paginated requests (limit=10 per page to comply with Dev Mode caps).
 */
public class SpotifyCandidateSongDAO implements CandidateSongDataAccessInterface {

    private static final String SEARCH_URL = "https://api.spotify.com/v1/search";
    private static final String ARTIST_URL = "https://api.spotify.com/v1/artists/";
    private static final int PAGE_LIMIT = 10;
    private static final int MAX_PAGES_PER_QUERY = 2;
    private static final int MAX_ARTIST_LOOKUPS_PER_RUN = 15;
    private static final int MIN_POPULARITY = 20;
    private static final int CONNECT_TIMEOUT_MS = 8000;
    private static final int READ_TIMEOUT_MS = 10000;

    private static final List<String> JUNK_KEYWORDS = Arrays.asList(
            "karaoke", "tribute", "lullaby", "8-bit", "ringtone",
            "made famous by", "instrumental cover", "cover version", "backing track"
    );

    private final Supplier<String> accessTokenProvider;
    private final Map<String, List<String>> artistGenreCache = new HashMap<>();

    /**
     * Constructs a SpotifyCandidateSongDAO with a dynamic OAuth access token provider.
     *
     * @param accessTokenProvider supplies the active user's Spotify Bearer token
     */
    public SpotifyCandidateSongDAO(Supplier<String> accessTokenProvider) {
        this.accessTokenProvider = accessTokenProvider;
    }

    @Override
    public List<Song> fetchCandidates(List<String> seedGenres,
                                      List<String> seedArtists,
                                      int minYear,
                                      int maxYear,
                                      int limit) {
        final String accessToken = accessTokenProvider.get();
        if (accessToken == null || accessToken.trim().isEmpty()) {
            return Collections.emptyList();
        }

        final List<SeedQuery> queries = buildQueries(seedGenres, seedArtists, minYear, maxYear);
        final Map<String, Song> collected = new LinkedHashMap<>();
        int artistLookupsRemaining = MAX_ARTIST_LOOKUPS_PER_RUN;

        for (SeedQuery seedQuery : queries) {
            if (collected.size() >= limit) {
                break;
            }
            for (int page = 0; page < MAX_PAGES_PER_QUERY && collected.size() < limit; page++) {
                final int offset = page * PAGE_LIMIT;
                final List<Song> pageSongs = executeSearch(
                        accessToken, seedQuery.query, seedQuery.impliedGenre,
                        offset, artistLookupsRemaining);
                if (pageSongs.isEmpty()) {
                    break;
                }
                for (Song song : pageSongs) {
                    collected.put(song.getSpotifyId(), song);
                    if (collected.size() >= limit) {
                        break;
                    }
                }
                artistLookupsRemaining = Math.max(0, artistLookupsRemaining - 3);
            }
        }

        return new ArrayList<>(collected.values());
    }

    private List<SeedQuery> buildQueries(List<String> seedGenres,
                                         List<String> seedArtists,
                                         int minYear,
                                         int maxYear) {
        final List<SeedQuery> queries = new ArrayList<>();
        final Set<String> seenQueries = new HashSet<>();
        final String yearClause = (minYear > 0 && maxYear >= minYear)
                ? " year:" + minYear + "-" + maxYear
                : "";

        if (seedGenres != null) {
            for (String genre : seedGenres) {
                if (genre == null || genre.trim().isEmpty()) {
                    continue;
                }
                final String clean = genre.trim().toLowerCase();
                addUniqueQuery(queries, seenQueries,
                        "genre:\"" + clean + "\"" + yearClause, clean);

                // Also query the broader parent genre (last word) for niche sub-genres.
                final String[] parts = clean.split("\\s+");
                if (parts.length > 1) {
                    final String broader = parts[parts.length - 1];
                    addUniqueQuery(queries, seenQueries,
                            "genre:\"" + broader + "\"" + yearClause, broader);
                }
            }
        }

        if (seedArtists != null) {
            for (String artist : seedArtists) {
                if (artist != null && !artist.trim().isEmpty()) {
                    addUniqueQuery(queries, seenQueries,
                            "artist:\"" + artist.trim() + "\"", "");
                }
            }
        }

        if ((seedGenres == null || seedGenres.isEmpty()) && !yearClause.isEmpty()) {
            addUniqueQuery(queries, seenQueries, yearClause.trim(), "");
        }
        return queries;
    }

    private void addUniqueQuery(List<SeedQuery> queries,
                                Set<String> seen,
                                String query,
                                String impliedGenre) {
        if (seen.add(query)) {
            queries.add(new SeedQuery(query, impliedGenre));
        }
    }

    private List<Song> executeSearch(String accessToken,
                                     String query,
                                     String impliedGenre,
                                     int offset,
                                     int artistLookupsBudget) {
        final List<Song> songs = new ArrayList<>();
        try {
            final String url = SEARCH_URL
                    + "?q=" + URLEncoder.encode(query, "UTF-8")
                    + "&type=track"
                    + "&limit=" + PAGE_LIMIT
                    + "&offset=" + offset;

            final JsonObject response = getJson(url, accessToken);
            if (response == null || !response.has("tracks")) {
                return songs;
            }
            final JsonObject tracksObj = response.getAsJsonObject("tracks");
            if (!tracksObj.has("items") || !tracksObj.get("items").isJsonArray()) {
                return songs;
            }

            int lookupsUsed = 0;
            for (JsonElement element : tracksObj.getAsJsonArray("items")) {
                if (!element.isJsonObject()) {
                    continue;
                }
                final JsonObject track = element.getAsJsonObject();
                final boolean canLookupArtist = lookupsUsed < artistLookupsBudget;
                final Song song = parseTrack(track, impliedGenre, accessToken, canLookupArtist);
                if (song != null) {
                    songs.add(song);
                    if (canLookupArtist && !song.getArtistIds().isEmpty()) {
                        lookupsUsed++;
                    }
                }
            }
        } catch (IOException ex) {
            // Skip failing search page gracefully.
        }
        return songs;
    }

    private Song parseTrack(JsonObject track,
                            String impliedGenre,
                            String accessToken,
                            boolean lookupArtistGenres) {
        if (!track.has("id") || !track.has("name")) {
            return null;
        }
        if (track.has("is_playable") && !track.get("is_playable").isJsonNull()
                && !track.get("is_playable").getAsBoolean()) {
            return null;
        }

        final String spotifyId = track.get("id").getAsString();
        final String title = track.get("name").getAsString();

        final List<String> artistNames = new ArrayList<>();
        final List<String> artistIds = new ArrayList<>();
        if (track.has("artists") && track.get("artists").isJsonArray()) {
            for (JsonElement elem : track.getAsJsonArray("artists")) {
                final JsonObject artist = elem.getAsJsonObject();
                if (artist.has("name")) {
                    artistNames.add(artist.get("name").getAsString());
                }
                if (artist.has("id")) {
                    artistIds.add(artist.get("id").getAsString());
                }
            }
        }
        if (artistNames.isEmpty()) {
            return null;
        }

        String albumName = "";
        int releaseYear = 0;
        if (track.has("album") && track.get("album").isJsonObject()) {
            final JsonObject album = track.getAsJsonObject("album");
            if (album.has("name") && !album.get("name").isJsonNull()) {
                albumName = album.get("name").getAsString();
            }
            if (album.has("release_date") && !album.get("release_date").isJsonNull()) {
                releaseYear = parseYear(album.get("release_date").getAsString());
            }
        }

        if (isJunkTrack(title, albumName, artistNames)) {
            return null;
        }

        String isrc = "";
        if (track.has("external_ids") && track.get("external_ids").isJsonObject()) {
            final JsonObject extIds = track.getAsJsonObject("external_ids");
            if (extIds.has("isrc") && !extIds.get("isrc").isJsonNull()) {
                isrc = extIds.get("isrc").getAsString();
            }
        }

        final List<String> genres = resolveGenres(
                artistIds, impliedGenre, accessToken, lookupArtistGenres);

        return new Song(
                spotifyId, title, artistNames, artistIds, albumName, genres, releaseYear, isrc);
    }

    private boolean isJunkTrack(String title, String album, List<String> artists) {
        final StringBuilder combined = new StringBuilder();
        combined.append(title.toLowerCase()).append(' ').append(album.toLowerCase());
        for (String artist : artists) {
            combined.append(' ').append(artist.toLowerCase());
        }
        final String text = combined.toString();
        for (String keyword : JUNK_KEYWORDS) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private List<String> resolveGenres(List<String> artistIds,
                                       String impliedGenre,
                                       String accessToken,
                                       boolean lookupArtistGenres) {
        final List<String> genres = new ArrayList<>();
        if (!artistIds.isEmpty()) {
            final String primaryArtistId = artistIds.get(0);
            if (artistGenreCache.containsKey(primaryArtistId)) {
                genres.addAll(artistGenreCache.get(primaryArtistId));
            } else if (lookupArtistGenres) {
                final List<String> fetched = fetchArtistGenres(primaryArtistId, accessToken);
                artistGenreCache.put(primaryArtistId, fetched);
                genres.addAll(fetched);
            }
        }
        // Only fall back to the search query's genre if artist lookup returned nothing.
        if (genres.isEmpty() && !impliedGenre.isEmpty()) {
            genres.add(impliedGenre.toLowerCase());
        }
        return genres;
    }

    private List<String> fetchArtistGenres(String artistId, String accessToken) {
        final List<String> genres = new ArrayList<>();
        try {
            final JsonObject artistObj = getJson(ARTIST_URL + artistId, accessToken);
            if (artistObj != null && artistObj.has("genres")
                    && artistObj.get("genres").isJsonArray()) {
                for (JsonElement elem : artistObj.getAsJsonArray("genres")) {
                    genres.add(elem.getAsString().toLowerCase());
                }
            }
        } catch (IOException ex) {
            // Fall back to implied query genre if artist lookup fails.
        }
        return genres;
    }

    private int parseYear(String releaseDate) {
        if (releaseDate == null || releaseDate.length() < 4) {
            return 0;
        }
        try {
            return Integer.parseInt(releaseDate.substring(0, 4));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private JsonObject getJson(String endpoint, String accessToken) throws IOException {
        HttpsURLConnection connection = null;
        try {
            connection = (HttpsURLConnection) new URL(endpoint).openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Authorization", "Bearer " + accessToken);
            connection.setRequestProperty("Accept", "application/json");
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);

            final int status = connection.getResponseCode();
            if (status < 200 || status >= 300) {
                return null;
            }
            final String body = readStream(connection.getInputStream());
            final JsonElement parsed = JsonParser.parseString(body);
            return parsed.isJsonObject() ? parsed.getAsJsonObject() : null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private String readStream(InputStream stream) throws IOException {
        if (stream == null) {
            return "";
        }
        final StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }

    private static final class SeedQuery {
        private final String query;
        private final String impliedGenre;

        private SeedQuery(String query, String impliedGenre) {
            this.query = query;
            this.impliedGenre = impliedGenre;
        }
    }
}