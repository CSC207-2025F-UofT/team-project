package Database;

import DataAccess.SpotifyMusicProfileDataAccessInterface;
import UseCases.Core.CachedMusicProfile;
import UseCases.Core.MusicProfile;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;

public class SpotifyMusicProfileDataAccessObject implements SpotifyMusicProfileDataAccessInterface {
    @Override
    public Optional<CachedMusicProfile> findByUsername(String username) throws SQLException {
        validateUsername(username);
        String sql = "SELECT spotify_user_id, top_track, top_artist, top_track_artist, top_genre, fetched_at "
                + "FROM public.spotify_music_profiles WHERE username = ?";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return Optional.empty();
                }
                Timestamp fetchedAt = results.getTimestamp("fetched_at");
                if (fetchedAt == null) {
                    throw new SQLException("Spotify profile cache row has no fetched timestamp.");
                }
                MusicProfile profile = new MusicProfile(
                        results.getString("spotify_user_id"),
                        results.getString("top_track"),
                        results.getString("top_artist"),
                        results.getString("top_track_artist"),
                        results.getString("top_genre"));
                return Optional.of(new CachedMusicProfile(profile, fetchedAt.toInstant()));
            }
        }
    }

    @Override
    public void save(String username, MusicProfile profile, Instant fetchedAt) throws SQLException {
        validateUsername(username);
        if (profile == null) {
            throw new IllegalArgumentException("Spotify music profile is required.");
        }
        if (profile.getUserId() == null || profile.getUserId().isEmpty()) {
            throw new IllegalArgumentException("Spotify user ID is required.");
        }
        if (fetchedAt == null) {
            throw new IllegalArgumentException("Spotify profile fetch timestamp is required.");
        }

        String sql = "INSERT INTO public.spotify_music_profiles "
                + "(username, spotify_user_id, top_track, top_artist, top_track_artist, top_genre, fetched_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) "
                + "ON CONFLICT (username) DO UPDATE SET spotify_user_id = EXCLUDED.spotify_user_id, "
                + "top_track = EXCLUDED.top_track, top_artist = EXCLUDED.top_artist, "
                + "top_track_artist = EXCLUDED.top_track_artist, top_genre = EXCLUDED.top_genre, "
                + "fetched_at = EXCLUDED.fetched_at";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, profile.getUserId());
            statement.setString(3, profile.getTopTrack());
            statement.setString(4, profile.getTopArtist());
            statement.setString(5, profile.getTopTrackArtist());
            statement.setString(6, profile.getTopGenre());
            statement.setTimestamp(7, Timestamp.from(fetchedAt));
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Saving Spotify music profile did not affect exactly one row.");
            }
        }
    }

    private static void validateUsername(String username) {
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }
    }
}
