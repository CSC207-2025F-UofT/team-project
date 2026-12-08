package data_access;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import entity.AudioFeatures;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import use_case.generate_playlist.AudioFeatureDataAccessInterface;

/**
 * Decorator around {@link AudioFeatureDataAccessInterface} that persists fetched
 * audio features to a local JSON file cache, avoiding redundant API calls and
 * protecting against external rate limits.
 */
public class CachingAudioFeatureDAO implements AudioFeatureDataAccessInterface {

    private final AudioFeatureDataAccessInterface delegate;
    private final File cacheFile;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Map<String, AudioFeatures> cache = new HashMap<>();

    /**
     * Wraps an existing AudioFeatureDataAccessInterface with local JSON file caching.
     *
     * @param delegate  the underlying API data access object
     * @param cachePath path to the local JSON cache file (e.g., "audio_features_cache.json")
     */
    public CachingAudioFeatureDAO(AudioFeatureDataAccessInterface delegate, String cachePath) {
        this.delegate = delegate;
        this.cacheFile = new File(cachePath);
        loadCache();
    }

    @Override
    public Map<String, AudioFeatures> getAudioFeatures(List<String> spotifyIds) {
        if (spotifyIds == null || spotifyIds.isEmpty()) {
            return Collections.emptyMap();
        }

        final Map<String, AudioFeatures> results = new HashMap<>();
        final List<String> missingIds = new ArrayList<>();

        for (String id : spotifyIds) {
            if (id == null || id.trim().isEmpty()) {
                continue;
            }
            final String cleanId = id.trim();
            if (cache.containsKey(cleanId)) {
                results.put(cleanId, cache.get(cleanId));
            } else {
                missingIds.add(cleanId);
            }
        }

        if (!missingIds.isEmpty()) {
            final Map<String, AudioFeatures> fetched = delegate.getAudioFeatures(missingIds);
            if (fetched != null && !fetched.isEmpty()) {
                cache.putAll(fetched);
                results.putAll(fetched);
                saveCache();
            }
        }

        return results;
    }

    private void loadCache() {
        if (!cacheFile.exists() || cacheFile.length() == 0) {
            return;
        }
        try (Reader reader = new InputStreamReader(
                new FileInputStream(cacheFile), StandardCharsets.UTF_8)) {
            final JsonElement parsed = JsonParser.parseReader(reader);
            if (!parsed.isJsonObject()) {
                return;
            }
            final JsonObject root = parsed.getAsJsonObject();
            for (String spotifyId : root.keySet()) {
                final JsonObject obj = root.getAsJsonObject(spotifyId);
                final AudioFeatures features = new AudioFeatures(
                        spotifyId,
                        obj.get("acousticness").getAsDouble(),
                        obj.get("danceability").getAsDouble(),
                        obj.get("energy").getAsDouble(),
                        obj.get("instrumentalness").getAsDouble(),
                        obj.get("liveness").getAsDouble(),
                        obj.get("loudness").getAsDouble(),
                        obj.get("speechiness").getAsDouble(),
                        obj.get("tempo").getAsDouble(),
                        obj.get("valence").getAsDouble()
                );
                cache.put(spotifyId, features);
            }
        } catch (IOException | RuntimeException ex) {
            // If the cache file is unreadable or malformed, start fresh cleanly.
            cache.clear();
        }
    }

    private void saveCache() {
        final JsonObject root = new JsonObject();
        for (String spotifyId : cache.keySet()) {
            final AudioFeatures f = cache.get(spotifyId);
            final JsonObject obj = new JsonObject();
            obj.addProperty("acousticness", f.getAcousticness());
            obj.addProperty("danceability", f.getDanceability());
            obj.addProperty("energy", f.getEnergy());
            obj.addProperty("instrumentalness", f.getInstrumentalness());
            obj.addProperty("liveness", f.getLiveness());
            obj.addProperty("loudness", f.getLoudness());
            obj.addProperty("speechiness", f.getSpeechiness());
            obj.addProperty("tempo", f.getTempo());
            obj.addProperty("valence", f.getValence());
            root.add(spotifyId, obj);
        }

        try (Writer writer = new OutputStreamWriter(
                new FileOutputStream(cacheFile), StandardCharsets.UTF_8)) {
            gson.toJson(root, writer);
        } catch (IOException ex) {
            throw new RuntimeException("Failed to save audio features cache", ex);
        }
    }
}