package DataAccess;

import UseCases.Core.MusicProfile;
import UseCases.SpotifyAuthorization.SpotifyAuthTokens;

public interface SpotifyDataAccessInterface {
    String buildAuthorizationUrl(String username, String state);

    SpotifyAuthTokens exchangeCodeForAccessTokens(String code, String state);

    SpotifyAuthTokens refreshAccessToken(SpotifyAuthTokens storedTokens);

    MusicProfile fetchUserMusicProfile(String accessToken);
}
