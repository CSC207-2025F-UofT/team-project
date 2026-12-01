package data_access.spotify;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import entity.Track;
import use_case.search_tracks.TrackSearchDataAccessInterface;
import use_case.search_tracks.TrackSearchException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Searches for tracks using the Spotify Web API ({@code GET /v1/search}).
 */
public class SpotifyTrackSearchDataAccessObject implements TrackSearchDataAccessInterface {

    /**
     * The largest {@code limit} Spotify accepts on the search endpoint for
     * Development Mode apps (reduced from 50 to 10 in February 2026).
     */
    public static final int MAX_RESULTS_PER_REQUEST = 10;

    private static final String SEARCH_URL = "https://api.spotify.com/v1/search";
    private static final int TIMEOUT_MS = 10_000;

    private static final int HTTP_UNAUTHORIZED = 401;
    private static final int HTTP_FORBIDDEN = 403;
    private static final int HTTP_TOO_MANY_REQUESTS = 429;

    /**
     * {@inheritDoc}
     *
     * <p>A {@code limit} above {@link #MAX_RESULTS_PER_REQUEST} is reduced to it.</p>
     */
    @Override
    public List<Track> searchTracks(String query, int limit, String accessToken)
            throws TrackSearchException {

        final int effectiveLimit = Math.max(1, Math.min(limit, MAX_RESULTS_PER_REQUEST));

        final String responseBody;
        try {
            responseBody = get(buildSearchUrl(query, effectiveLimit), accessToken);
        } catch (IOException ex) {
            throw new TrackSearchException(
                    "Could not reach Spotify. Check your internet connection and try again.", ex);
        }

        try {
            return parseTracks(responseBody);
        } catch (JsonParseException | IllegalStateException ex) {
            throw new TrackSearchException("Spotify returned an unexpected response.", ex);
        }
    }

    private String buildSearchUrl(String query, int limit) throws UnsupportedEncodingException {
        return SEARCH_URL
                + "?q=" + encode(query)
                + "&type=track"
                + "&limit=" + limit;
    }

    private String get(String endpoint, String accessToken)
            throws IOException, TrackSearchException {

        final HttpURLConnection connection = (HttpURLConnection) new URL(endpoint).openConnection();
        try {
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setRequestProperty("Authorization", "Bearer " + accessToken);
            connection.setRequestProperty("Accept", "application/json");

            final int status = connection.getResponseCode();
            final boolean success = status >= 200 && status < 300;
            final String body = readBody(success
                    ? connection.getInputStream()
                    : connection.getErrorStream());

            if (!success) {
                throw new TrackSearchException(describeError(status, body));
            }
            return body;
        } finally {
            connection.disconnect();
        }
    }

    private String readBody(InputStream stream) throws IOException {
        if (stream == null) {
            return "";
        }

        final StringBuilder body = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                body.append(line);
            }
        }
        return body.toString();
    }

    private String describeError(int status, String body) {
        switch (status) {
            case HTTP_UNAUTHORIZED:
                return "Spotify rejected your session. Disconnect and reconnect Spotify, then try again.";
            case HTTP_FORBIDDEN:
                return "Spotify denied the search request: " + extractErrorMessage(body, "access forbidden");
            case HTTP_TOO_MANY_REQUESTS:
                return "Spotify is receiving too many requests. Wait a moment and try again.";
            default:
                return "Spotify search failed (HTTP " + status + "): "
                        + extractErrorMessage(body, "unknown error");
        }
    }

    /**
     * Extracts {@code error.message} from a Spotify error body, e.g.
     * {@code {"error": {"status": 400, "message": "Invalid limit"}}}.
     */
    private String extractErrorMessage(String body, String fallback) {
        try {
            final JsonElement root = JsonParser.parseString(body);
            if (root.isJsonObject()) {
                final JsonObject error = getObject(root.getAsJsonObject(), "error");
                final String message = getString(error, "message");
                if (!message.isEmpty()) {
                    return message;
                }
            }
        } catch (JsonParseException | IllegalStateException ex) {
            // The body was not the documented JSON error format; use the fallback.
        }
        return fallback;
    }

    private List<Track> parseTracks(String responseBody) {
        final List<Track> tracks = new ArrayList<>();

        final JsonObject root = JsonParser.parseString(responseBody).getAsJsonObject();
        final JsonArray items = getArray(getObject(root, "tracks"), "items");

        for (JsonElement item : items) {
            if (item != null && item.isJsonObject()) {
                final Track track = parseTrack(item.getAsJsonObject());
                if (track != null) {
                    tracks.add(track);
                }
            }
        }
        return tracks;
    }

    /**
     * Converts one Spotify track object into a {@link Track}.
     *
     * @return the track, or null if it lacks an id or a name
     */
    private Track parseTrack(JsonObject item) {
        final String id = getString(item, "id");
        final String title = getString(item, "name");
        if (id.isEmpty() || title.isEmpty()) {
            return null;
        }

        final List<String> artistNames = new ArrayList<>();
        for (JsonElement artist : getArray(item, "artists")) {
            if (artist != null && artist.isJsonObject()) {
                final String artistName = getString(artist.getAsJsonObject(), "name");
                if (!artistName.isEmpty()) {
                    artistNames.add(artistName);
                }
            }
        }

        final String albumName = getString(getObject(item, "album"), "name");
        final long durationMs = Math.max(0L, getLong(item, "duration_ms"));

        return new Track(id, title, artistNames, albumName, durationMs);
    }

    private static JsonObject getObject(JsonObject parent, String key) {
        final JsonElement element = parent.get(key);
        return element != null && element.isJsonObject()
                ? element.getAsJsonObject()
                : new JsonObject();
    }

    private static JsonArray getArray(JsonObject parent, String key) {
        final JsonElement element = parent.get(key);
        return element != null && element.isJsonArray()
                ? element.getAsJsonArray()
                : new JsonArray();
    }

    private static String getString(JsonObject parent, String key) {
        final JsonElement element = parent.get(key);
        return element != null && element.isJsonPrimitive()
                ? element.getAsString()
                : "";
    }

    private static long getLong(JsonObject parent, String key) {
        final JsonElement element = parent.get(key);
        return element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()
                ? element.getAsLong()
                : 0L;
    }

    /**
     * Percent-encodes a query parameter value. {@link URLEncoder} produces form encoding,
     * which writes spaces as '+', so those are converted to "%20".
     */
    private static String encode(String value) throws UnsupportedEncodingException {
        return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
    }
}
