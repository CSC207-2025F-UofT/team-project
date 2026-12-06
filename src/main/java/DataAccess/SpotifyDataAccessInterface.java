package DataAccess;

import Entities.MusicProfile;


public interface SpotifyDataAccessInterface {
    String buildAuthorizationUrl(String state);
    String exchangeCodeForAccessTokens(String code);
    MusicProfile fetchUserMusicProfile(String accessToken);

}
