package UseCases.Core;

import DataAccess.SpotifyAuthTokenDataAccessInterface;
import DataAccess.SpotifyDataAccessInterface;
import DataAccess.SpotifyMusicProfileDataAccessInterface;
import SpotifyApi.SpotifyApiException;
import UseCases.SpotifyAuthorization.SpotifyAuthTokens;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

public class SpotifyMusicProfileProvider {
    private static final Duration CACHE_LIFETIME = Duration.ofHours(24);

    private final SpotifyDataAccessInterface spotifyGateway;
    private final SpotifyAuthTokenDataAccessInterface tokenDataAccess;
    private final SpotifyMusicProfileDataAccessInterface profileDataAccess;
    private final Clock clock;

    public SpotifyMusicProfileProvider(
            SpotifyDataAccessInterface spotifyGateway,
            SpotifyAuthTokenDataAccessInterface tokenDataAccess,
            SpotifyMusicProfileDataAccessInterface profileDataAccess) {
        this(spotifyGateway, tokenDataAccess, profileDataAccess, Clock.systemUTC());
    }

    SpotifyMusicProfileProvider(
            SpotifyDataAccessInterface spotifyGateway,
            SpotifyAuthTokenDataAccessInterface tokenDataAccess,
            SpotifyMusicProfileDataAccessInterface profileDataAccess,
            Clock clock) {
        this.spotifyGateway = Objects.requireNonNull(spotifyGateway, "Spotify gateway is required.");
        this.tokenDataAccess = Objects.requireNonNull(tokenDataAccess, "Spotify token data access is required.");
        this.profileDataAccess = Objects.requireNonNull(profileDataAccess, "Spotify profile data access is required.");
        this.clock = Objects.requireNonNull(clock, "Clock is required.");
    }

    public MusicProfile getProfile(String username) throws SQLException {
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }

        Instant now = clock.instant();
        Optional<CachedMusicProfile> cachedProfile = profileDataAccess.findByUsername(username);
        if (cachedProfile.isPresent() && isFresh(cachedProfile.get().getFetchedAt(), now)) {
            return cachedProfile.get().getMusicProfile();
        }

        Optional<SpotifyAuthTokens> storedTokens = tokenDataAccess.findByUsername(username);
        if (!storedTokens.isPresent()) {
            throw new SpotifyAuthorizationRequiredException(
                    "Spotify authorization is required for this user.");
        }

        SpotifyAuthTokens refreshedTokens;
        try {
            refreshedTokens = spotifyGateway.refreshAccessToken(storedTokens.get());
        } catch (SpotifyApiException e) {
            if ("invalid_grant".equals(e.getSpotifyErrorCode())) {
                throw new SpotifyAuthorizationRequiredException(
                        "Spotify authorization expired; the user must authorize again.", e);
            }
            throw e;
        }

        tokenDataAccess.save(refreshedTokens);
        MusicProfile musicProfile = spotifyGateway.fetchUserMusicProfile(refreshedTokens.getAccessToken());
        profileDataAccess.save(username, musicProfile, clock.instant());
        return musicProfile;
    }

    private static boolean isFresh(Instant fetchedAt, Instant now) {
        return fetchedAt != null
                && !fetchedAt.isAfter(now)
                && fetchedAt.isAfter(now.minus(CACHE_LIFETIME));
    }
}
