package data_access;

import entity.SpotifyConnection;
import use_case.connect_spotify.SpotifyConnectionDataAccessInterface;

import java.util.HashMap;
import java.util.Map;

public class InMemorySpotifyConnectionDataAccessObject
        implements SpotifyConnectionDataAccessInterface {

    private final Map<String, SpotifyConnection> connections =
            new HashMap<>();

    @Override
    public void save(String userId, SpotifyConnection connection) {
        connections.put(userId, connection);
    }

    @Override
    public SpotifyConnection get(String userId) {
        return connections.get(userId);
    }

    @Override
    public void delete(String userId) {
        connections.remove(userId);
    }
}