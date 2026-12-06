package UseCases.SpotifyAuthorization.InitiateSpotifyAuth;

import BoundaryData.OutputData;

public class InitiateSpotifyAuthOutputData extends OutputData{
    private String authorizationUrl;
    private String state;

    public InitiateSpotifyAuthOutputData(String authorizationUrl, String state) {
        this.authorizationUrl = authorizationUrl;
        this.state = state;
    }

    public String getAuthorizationUrl() {return authorizationUrl;}

    public String getState() {return state;}
}
