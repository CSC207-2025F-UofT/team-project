package UseCases.SpotifyAuthorization.CompleteSpotifyAuth;

import Boundary.OutputBoundary;

public interface CompleteSpotifyAuthOutputBoundary extends OutputBoundary{

    void PrepareSuccessView(CompleteSpotifyAuthOutputData completeSpotifyAuthOutputData);

}
