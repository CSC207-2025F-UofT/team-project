package data_access;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import entity.AudioFeatures;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.net.ssl.HttpsURLConnection;
import use_case.generate_playlist.AudioFeatureDataAccessInterface;

/**
 * Data access object that retrieves 9-D numerical audio features from the
 * ReccoBeats API using Spotify Track IDs (batched up to 40 IDs per request).
 */
public class ReccoBeatsAudioFeatureDAO implements AudioFeatureDataAccessInterface {

    private static final String ENDPOINT = "https://api.reccobeats.com/v1/audio-features?ids=";
    private static final String SPOTIFY_TRACK_PREFIX = "https://open.spotify.com/track/";
    private static final int MAX_BATCH_SIZE = 40;
    private static final int CONNECT_TIMEOUT_MS = 8000;
    private static final int READ_TIMEOUT_MS = 10000;

    @Override
    public Map<String, AudioFeatures> getAudioFeatures(List<String> spotifyIds) {
        if (spotifyIds == null || spotifyIds.isEmpty()) {
            return Collections.emptyMap();
        }

        final Set<String> uniqueIds = new LinkedHashSet<>();
        for (String id : spotifyIds) {
            if (id != null && !id.trim().isEmpty()) {
                uniqueIds.add(id.trim());
            }
        }
        final List<String> idList = new ArrayList<>(uniqueIds);
        final Map<String, AudioFeatures> results = new HashMap<>();

        for (int start = 0; start < idList.size(); start += MAX_BATCH_SIZE) {
            final int end = Math.min(start + MAX_BATCH_SIZE, idList.size());
            final List<String> batch = idList.subList(start, end);
            fetchBatch(batch, results);
        }

        return results;
    }

    private void fetchBatch(List<String> batchIds, Map<String, AudioFeatures> results) {
        HttpsURLConnection connection = null;
        try {
            final String joinedIds = String.join(",", batchIds);
            final String requestUrl = ENDPOINT + URLEncoder.encode(joinedIds, "UTF-8");
            connection = (HttpsURLConnection) new URL(requestUrl).openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);

            final int status = connection.getResponseCode();
            if (status < 200 || status >= 300) {
                return;
            }

            final String body = readStream(connection.getInputStream());
            parseResponse(body, results);
        } catch (IOException ex) {
            // Allow graceful fallback to genre and era scorers when API is unreachable.
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private void parseResponse(String jsonBody, Map<String, AudioFeatures> results) {
        final JsonElement parsed = JsonParser.parseString(jsonBody);
        if (!parsed.isJsonObject()) {
            return;
        }
        final JsonObject root = parsed.getAsJsonObject();
        if (!root.has("content") || !root.get("content").isJsonArray()) {
            return;
        }

        final JsonArray content = root.getAsJsonArray("content");
        for (JsonElement element : content) {
            if (!element.isJsonObject()) {
                continue;
            }
            final JsonObject item = element.getAsJsonObject();
            final String spotifyId = extractSpotifyId(item);
            if (spotifyId.isEmpty()) {
                continue;
            }

            final AudioFeatures features = new AudioFeatures(
                    spotifyId,
                    getDouble(item, "acousticness", 0.5),
                    getDouble(item, "danceability", 0.5),
                    getDouble(item, "energy", 0.5),
                    getDouble(item, "instrumentalness", 0.0),
                    getDouble(item, "liveness", 0.1),
                    getDouble(item, "loudness", -10.0),
                    getDouble(item, "speechiness", 0.05),
                    getDouble(item, "tempo", 120.0),
                    getDouble(item, "valence", 0.5)
            );
            results.put(spotifyId, features);
        }
    }

    /**
     * ReccoBeats returns its own UUID under "id" and stores the Spotify track URL under "href".
     */
    private String extractSpotifyId(JsonObject item) {
        if (item.has("href") && !item.get("href").isJsonNull()) {
            String href = item.get("href").getAsString().trim();
            if (href.startsWith(SPOTIFY_TRACK_PREFIX)) {
                href = href.substring(SPOTIFY_TRACK_PREFIX.length());
                final int queryIdx = href.indexOf('?');
                if (queryIdx >= 0) {
                    href = href.substring(0, queryIdx);
                }
                return href;
            }
        }
        if (item.has("id") && !item.get("id").isJsonNull()) {
            return item.get("id").getAsString().trim();
        }
        return "";
    }

    private double getDouble(JsonObject obj, String field, double defaultValue) {
        if (!obj.has(field) || obj.get(field).isJsonNull()) {
            return defaultValue;
        }
        return obj.get(field).getAsDouble();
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
}