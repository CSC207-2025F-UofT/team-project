package UseCases.SpotifyAuthorization;

import java.time.Instant;

public class SpotifyAuthTokens {
    private final String username;
    private final String accessToken;
    private final String refreshToken;
    private final String scopes;
    private final Instant authorizedAt;
    private final Long expiresInSeconds;

    public SpotifyAuthTokens(
            String username,
            String accessToken,
            String refreshToken,
            String scopes,
            Instant authorizedAt,
            Long expiresInSeconds) {
        this.username = username;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.scopes = scopes;
        this.authorizedAt = authorizedAt;
        this.expiresInSeconds = expiresInSeconds;
    }

    public String getUsername() {
        return username;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public String getScopes() {
        return scopes;
    }

    public Instant getAuthorizedAt() {
        return authorizedAt;
    }

    public Long getExpiresInSeconds() {
        return expiresInSeconds;
    }
}
