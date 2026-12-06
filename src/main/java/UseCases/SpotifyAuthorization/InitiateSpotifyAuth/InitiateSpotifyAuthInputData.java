package UseCases.SpotifyAuthorization.InitiateSpotifyAuth;

import BoundaryData.InputData;

public class InitiateSpotifyAuthInputData extends InputData {

    private final String userId;

    public InitiateSpotifyAuthInputData(String userId) {
        this.userId = userId;
    }

    public String getUserId() {return userId;}

}
