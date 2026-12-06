package UseCases.SpotifyAuthorization.InitiateSpotifyAuth;

import DataAccess.SpotifyDataAccessInterface;

import java.util.UUID;

public class InitiateSpotifyAuthInteractor implements InitiateSpotifyAuthInputBoundary {

    private final SpotifyDataAccessInterface spotifyGateway;
    private final InitiateSpotifyAuthOutputBoundary presenter;

    public InitiateSpotifyAuthInteractor(SpotifyDataAccessInterface spotifyGateway,
                                         InitiateSpotifyAuthOutputBoundary presenter) {
        this.spotifyGateway = spotifyGateway;
        this.presenter = presenter;
    }

    @Override
    public void execute(InitiateSpotifyAuthInputData initiateSpotifyAuthInputData) {
        String state = initiateSpotifyAuthInputData.getUserId() + ":" + UUID.randomUUID();
        String authUrl = spotifyGateway.buildAuthorizationUrl(state);

        presenter.prepareSuccessView(new InitiateSpotifyAuthOutputData(authUrl, state));
    }
}
