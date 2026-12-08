package UseCases.Core;

import DataAccess.SpotifyAuthTokenDataAccessInterface;
import DataAccess.SpotifyDataAccessInterface;
import DataAccess.SpotifyMusicProfileDataAccessInterface;
import SpotifyApi.SpotifyApiException;
import UseCases.SpotifyAuthorization.SpotifyAuthTokens;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;

public class SpotifyMusicProfileProviderTest {
    private static final Instant NOW = Instant.parse("2025-01-01T12:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    @Test
    public void returnsFreshCacheWithoutRefreshingSpotifyToken() throws SQLException {
        MusicProfile cachedMusic = new MusicProfile("spotify-id", "Track", "Artist", "Track Artist", "Genre");
        FakeProfileAccess profiles = new FakeProfileAccess(
                new CachedMusicProfile(cachedMusic, NOW.minusSeconds(60)));
        FakeTokenAccess tokens = new FakeTokenAccess();
        FakeSpotifyGateway spotify = new FakeSpotifyGateway();

        MusicProfile result = provider(spotify, tokens, profiles).getProfile("user");

        assertSame(cachedMusic, result);
        assertEquals(0, spotify.refreshCalls);
        assertEquals(0, profiles.saveCalls);
    }

    @Test
    public void returnsExpiredDemoCacheWithoutRequiringSpotifyAuthorization() throws SQLException {
        MusicProfile demoMusic = new MusicProfile("demo-user-id", "Track", "Artist", "Track Artist", "Genre");
        FakeProfileAccess profiles = new FakeProfileAccess(
                new CachedMusicProfile(demoMusic, NOW.minusSeconds(7 * 86400)));
        FakeTokenAccess tokens = new FakeTokenAccess();
        tokens.tokens = Optional.empty();
        FakeSpotifyGateway spotify = new FakeSpotifyGateway();

        MusicProfile result = provider(spotify, tokens, profiles).getProfile("user");

        assertSame(demoMusic, result);
        assertEquals(0, spotify.refreshCalls);
        assertEquals(0, profiles.saveCalls);
    }

    @Test
    public void staleCacheRefreshesTokenAndReplacesProfile() throws SQLException {
        FakeProfileAccess profiles = new FakeProfileAccess(
                new CachedMusicProfile(new MusicProfile("old-id", null, null, null, null), NOW.minusSeconds(86400)));
        FakeTokenAccess tokens = new FakeTokenAccess();
        FakeSpotifyGateway spotify = new FakeSpotifyGateway();

        MusicProfile result = provider(spotify, tokens, profiles).getProfile("user");

        assertEquals("new-id", result.getUserId());
        assertEquals(1, spotify.refreshCalls);
        assertEquals(1, spotify.fetchCalls);
        assertEquals(1, tokens.saveCalls);
        assertEquals(1, profiles.saveCalls);
        assertEquals(NOW, profiles.savedAt);
    }

    @Test
    public void missingRefreshTokenRequiresAuthorization() throws SQLException {
        FakeSpotifyGateway spotify = new FakeSpotifyGateway();
        FakeTokenAccess tokens = new FakeTokenAccess();
        tokens.tokens = Optional.empty();

        try {
            provider(spotify, tokens, new FakeProfileAccess(null)).getProfile("user");
            fail("Expected Spotify authorization to be required.");
        } catch (SpotifyAuthorizationRequiredException expected) {
            assertEquals(0, spotify.refreshCalls);
        }
    }

    @Test
    public void invalidGrantRequiresAuthorizationAgain() throws SQLException {
        FakeSpotifyGateway spotify = new FakeSpotifyGateway();
        spotify.refreshFailure = new SpotifyApiException("expired", 400, "invalid_grant");

        try {
            provider(spotify, new FakeTokenAccess(), new FakeProfileAccess(null)).getProfile("user");
            fail("Expected Spotify authorization to be required.");
        } catch (SpotifyAuthorizationRequiredException expected) {
            assertEquals(0, spotify.fetchCalls);
        }
    }

    private static SpotifyMusicProfileProvider provider(
            FakeSpotifyGateway spotify, FakeTokenAccess tokens, FakeProfileAccess profiles) {
        return new SpotifyMusicProfileProvider(spotify, tokens, profiles, CLOCK);
    }

    private static final class FakeTokenAccess implements SpotifyAuthTokenDataAccessInterface {
        private Optional<SpotifyAuthTokens> tokens = Optional.of(new SpotifyAuthTokens(
                "user", null, "refresh", "user-top-read", NOW, null));
        private int saveCalls;

        @Override
        public Optional<SpotifyAuthTokens> findByUsername(String username) {
            return tokens;
        }

        @Override
        public void save(SpotifyAuthTokens tokens) {
            saveCalls++;
            this.tokens = Optional.of(tokens);
        }

        @Override
        public void deleteByUsername(String username) {
            tokens = Optional.empty();
        }
    }

    private static final class FakeProfileAccess implements SpotifyMusicProfileDataAccessInterface {
        private Optional<CachedMusicProfile> cached;
        private int saveCalls;
        private Instant savedAt;

        private FakeProfileAccess(CachedMusicProfile cached) {
            this.cached = Optional.ofNullable(cached);
        }

        @Override
        public Optional<CachedMusicProfile> findByUsername(String username) {
            return cached;
        }

        @Override
        public void save(String username, MusicProfile profile, Instant fetchedAt) {
            saveCalls++;
            savedAt = fetchedAt;
            cached = Optional.of(new CachedMusicProfile(profile, fetchedAt));
        }
    }

    private static final class FakeSpotifyGateway implements SpotifyDataAccessInterface {
        private int refreshCalls;
        private int fetchCalls;
        private SpotifyApiException refreshFailure;

        @Override
        public String buildAuthorizationUrl(String username, String state) {
            throw new UnsupportedOperationException();
        }

        @Override
        public SpotifyAuthTokens exchangeCodeForAccessTokens(String code, String state) {
            throw new UnsupportedOperationException();
        }

        @Override
        public SpotifyAuthTokens refreshAccessToken(SpotifyAuthTokens storedTokens) {
            refreshCalls++;
            if (refreshFailure != null) {
                throw refreshFailure;
            }
            return new SpotifyAuthTokens("user", "access", "refresh", "user-top-read", NOW, 3600L);
        }

        @Override
        public MusicProfile fetchUserMusicProfile(String accessToken) {
            fetchCalls++;
            return new MusicProfile("new-id", "Track", "Artist", "Track Artist", "Genre");
        }
    }
}
