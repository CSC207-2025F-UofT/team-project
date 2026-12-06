package UseCases.SpotifyAuthorization.InitiateSpotifyAuth;

import Boundary.InputBoundary;

public interface InitiateSpotifyAuthInputBoundary extends InputBoundary{
    void execute(InitiateSpotifyAuthInputData initiateSpotifyAuthInputData);
}
