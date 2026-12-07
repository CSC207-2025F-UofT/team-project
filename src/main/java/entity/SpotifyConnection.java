package entity;

public class SpotifyConnection {

    String spotifyUserId;
    String displayName;
    String accessToken;
    String refreshToken;
    long expiresAt;
    String scope;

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

    public String getScope() {
        return scope;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() >= expiresAt;
    }
}