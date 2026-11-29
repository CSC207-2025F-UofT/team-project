package use_case.connect_spotify;

import entity.SpotifyConnection;

public interface SpotifyConnectionDataAccessInterface {

    void save(String userId, SpotifyConnection connection);

    SpotifyConnection get(String userId);

    void delete(String userId);
}