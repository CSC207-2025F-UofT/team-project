package Database;

import DataAccess.SpotifyAuthTokenDataAccessInterface;
import UseCases.SpotifyAuthorization.SpotifyAuthTokens;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;

public class SpotifyAuthTokenDataAccessObject implements SpotifyAuthTokenDataAccessInterface {
    @Override
    public Optional<SpotifyAuthTokens> findByUsername(String username) throws SQLException {
        validateUsername(username);
        String sql = "SELECT username, refresh_token, scopes, authorized_at "
                + "FROM public.spotify_auth_tokens WHERE username = ?";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return Optional.empty();
                }
                Timestamp authorizedAt = results.getTimestamp("authorized_at");
                if (authorizedAt == null) {
                    throw new SQLException("Spotify token row has no authorization timestamp.");
                }
                return Optional.of(new SpotifyAuthTokens(
                        results.getString("username"),
                        null,
                        results.getString("refresh_token"),
                        results.getString("scopes"),
                        authorizedAt.toInstant(),
                        null));
            }
        }
    }

    @Override
    public void save(SpotifyAuthTokens tokens) throws SQLException {
        if (tokens == null) {
            throw new IllegalArgumentException("Spotify tokens are required.");
        }
        validateUsername(tokens.getUsername());
        if (tokens.getRefreshToken() == null || tokens.getRefreshToken().isEmpty()) {
            throw new IllegalArgumentException("Spotify refresh token is required.");
        }
        Instant authorizedAt = tokens.getAuthorizedAt();
        if (authorizedAt == null) {
            throw new IllegalArgumentException("Spotify authorization timestamp is required.");
        }

        String sql = "INSERT INTO public.spotify_auth_tokens "
                + "(username, refresh_token, scopes, authorized_at) VALUES (?, ?, ?, ?) "
                + "ON CONFLICT (username) DO UPDATE SET refresh_token = EXCLUDED.refresh_token, "
                + "scopes = EXCLUDED.scopes, authorized_at = EXCLUDED.authorized_at";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tokens.getUsername());
            statement.setString(2, tokens.getRefreshToken());
            statement.setString(3, tokens.getScopes());
            statement.setTimestamp(4, Timestamp.from(authorizedAt));
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Saving Spotify tokens did not affect exactly one row.");
            }
        }
    }

    @Override
    public void deleteByUsername(String username) throws SQLException {
        validateUsername(username);
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM public.spotify_auth_tokens WHERE username = ?")) {
            statement.setString(1, username);
            statement.executeUpdate();
        }
    }

    private static void validateUsername(String username) {
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }
    }
}
