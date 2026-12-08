package DataAccess;

import UseCases.SpotifyAuthorization.SpotifyAuthTokens;
import java.sql.SQLException;
import java.util.Optional;

public interface SpotifyAuthTokenDataAccessInterface {
    Optional<SpotifyAuthTokens> findByUsername(String username) throws SQLException;

    void save(SpotifyAuthTokens tokens) throws SQLException;

    void deleteByUsername(String username) throws SQLException;
}
