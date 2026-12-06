package UseCases.SpotifyAuthorization.InitiateSpotifyAuth;

import Boundary.OutputBoundary;

public interface InitiateSpotifyAuthOutputBoundary extends OutputBoundary{

    void prepareSuccessView(InitiateSpotifyAuthOutputData initiateSpotifyAuthOutputData);

}
