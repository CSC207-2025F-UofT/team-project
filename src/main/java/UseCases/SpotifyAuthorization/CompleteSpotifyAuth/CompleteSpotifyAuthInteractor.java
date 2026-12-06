package UseCases.SpotifyAuthorization.CompleteSpotifyAuth;

import Entities.MusicProfile;
import Entities.User;
import DataAccess.SpotifyDataAccessInterface;
import DataAccess.UserDataAccessInterface;

public class CompleteSpotifyAuthInteractor implements CompleteSpotifyAuthInputBoundary{

    private final SpotifyDataAccessInterface spotifyGateway;
    private final UserDataAccessInterface userRepository; //save user to database later
    private final CompleteSpotifyAuthOutputBoundary presenter;

    public CompleteSpotifyAuthInteractor(SpotifyDataAccessInterface spotifyGateway,
                                         UserDataAccessInterface userRepository,
                                         CompleteSpotifyAuthOutputBoundary presenter) {
        this.spotifyGateway = spotifyGateway;
        this.userRepository = userRepository;
        this.presenter = presenter;
    }

    @Override
    public void execute(CompleteSpotifyAuthInputData completeSpotifyAuthInputData) {
        String accessToken = spotifyGateway.exchangeCodeForAccessTokens(completeSpotifyAuthInputData.getCode());
        MusicProfile musicProfile = spotifyGateway.fetchUserMusicProfile(accessToken);
        CompleteSpotifyAuthOutputData completeSpotifyAuthOutputData = new CompleteSpotifyAuthOutputData(
                musicProfile.getUserId(), musicProfile.getTopTrack(), musicProfile.getTopTrackArtist(),
                musicProfile.getTopArtist(), musicProfile.getTopGenre());

        presenter.prepareSuccessView(completeSpotifyAuthOutputData);
    }
}
