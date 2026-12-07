package UseCases.SpotifyAuthorization.CompleteSpotifyAuth;

import Boundary.InputBoundary;

public interface CompleteSpotifyAuthInputBoundary extends InputBoundary{

    void execute(CompleteSpotifyAuthInputData completeSpotifyAuthInputData);

}
