package UseCases.SpotifyAuthorization.CompleteSpotifyAuth;

import BoundaryData.OutputData;

public class CompleteSpotifyAuthOutputData extends OutputData{

    private final String userId;
    private final String accessToken;
    private final String refreshToken;
    private final int expiresInSeconds;

    public CompleteSpotifyAuthOutputData(String userId, String accessToken, String refreshToken, int expiresInSeconds) {
        this.userId = userId;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expiresInSeconds = expiresInSeconds;
    }

    public String getUserId() {return userId;}

    public String getAccessToken() {return accessToken;}

    public String getRefreshToken() {return refreshToken;}

    public Integer getExpiresInSeconds() {return expiresInSeconds;}
}
