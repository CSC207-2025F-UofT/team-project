package data_access.spotify;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import entity.SpotifyConnection;
import use_case.connect_spotify.SpotifyConnectionDataAccessInterface;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class FileSpotifyConnectionDataAccessObject
        implements SpotifyConnectionDataAccessInterface {

    private final Path filePath;

    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private final Type connectionMapType =
            new TypeToken<Map<String, SpotifyConnection>>() {}
                    .getType();

    private final Map<String, SpotifyConnection> connections;

    public FileSpotifyConnectionDataAccessObject() {
        this.filePath = Paths.get(
                System.getProperty("user.home"),
                ".music-explorer",
                "spotify-connections.json"
        );

        this.connections = load();
    }

    private Map<String, SpotifyConnection> load() {
        if (!Files.exists(filePath)) {
            return new HashMap<>();
        }

        try (Reader reader = Files.newBufferedReader(filePath)) {
            Map<String, SpotifyConnection> loaded =
                    gson.fromJson(reader, connectionMapType);

            return loaded == null ? new HashMap<>() : loaded;

        } catch (IOException ex) {
            throw new RuntimeException(
                    "Could not load Spotify connections.", ex);
        }
    }

    private void persist() {
        try {
            Files.createDirectories(filePath.getParent());

            try (Writer writer = Files.newBufferedWriter(filePath)) {
                gson.toJson(connections, writer);
            }

        } catch (IOException ex) {
            throw new RuntimeException(
                    "Could not save Spotify connections.", ex);
        }
    }

    @Override
    public synchronized void save(
            String userId, SpotifyConnection connection) {

        connections.put(userId, connection);
        persist();
    }

    @Override
    public synchronized SpotifyConnection get(String userId) {
        return connections.get(userId);
    }

    @Override
    public synchronized void delete(String userId) {
        connections.remove(userId);
        persist();
    }
}
