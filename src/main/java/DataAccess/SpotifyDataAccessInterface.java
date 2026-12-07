package DataAccess;

import UseCases.Core.MusicProfile;


public interface SpotifyDataAccessInterface {
    String buildAuthorizationUrl(String state);
    String exchangeCodeForAccessTokens(String code);
    MusicProfile fetchUserMusicProfile(String accessToken);

}
