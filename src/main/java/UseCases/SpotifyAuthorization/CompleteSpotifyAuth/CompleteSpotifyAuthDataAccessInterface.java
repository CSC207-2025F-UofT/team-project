package UseCases.SpotifyAuthorization.CompleteSpotifyAuth;

import UseCases.SpotifyAuthorization.SpotifyAuthTokens;

public interface CompleteSpotifyAuthDataAccessInterface {
    String buildAuthorizationUrl(String state);
    SpotifyAuthTokens exchangeCodeForTokens(String authorizationCode);
}
