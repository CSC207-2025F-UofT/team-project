package DataAccess;

import UseCases.Core.CachedMusicProfile;
import UseCases.Core.MusicProfile;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Optional;

public interface SpotifyMusicProfileDataAccessInterface {
    Optional<CachedMusicProfile> findByUsername(String username) throws SQLException;

    void save(String username, MusicProfile profile, Instant fetchedAt) throws SQLException;
}
