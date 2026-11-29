package entity;

public class SpotifyConnection {

    private final String spotifyUserId;
    private final String displayName;
    private final String accessToken;
    private final String refreshToken;
    private final long expiresAt;
    private final String scope;

    public SpotifyConnection(
            String spotifyUserId,
            String displayName,
            String accessToken,
            String refreshToken,
            long expiresAt,
            String scope) {

        this.spotifyUserId = spotifyUserId;
        this.displayName = displayName;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expiresAt = expiresAt;
        this.scope = scope;
    }

    public String getSpotifyUserId() {
        return spotifyUserId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public long getExpiresAt() {
        return expiresAt;
    }

    public String getScope() {
        return scope;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() >= expiresAt;
    }
}