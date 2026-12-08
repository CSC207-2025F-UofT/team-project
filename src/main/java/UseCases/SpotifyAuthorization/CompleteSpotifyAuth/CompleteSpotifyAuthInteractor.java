package UseCases.SpotifyAuthorization.CompleteSpotifyAuth;

import DataAccess.SpotifyAuthTokenDataAccessInterface;
import DataAccess.SpotifyDataAccessInterface;
import DataAccess.SpotifyMusicProfileDataAccessInterface;
import DataAccess.UserProfileDataAccessInterface;
import Entities.UserProfile;
import UseCases.Core.MusicProfile;
import UseCases.SpotifyAuthorization.SpotifyAuthTokens;

import java.sql.SQLException;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

public class CompleteSpotifyAuthInteractor implements CompleteSpotifyAuthInputBoundary {

    private final SpotifyDataAccessInterface spotifyGateway;
    private final SpotifyAuthTokenDataAccessInterface tokenDataAccess;
    private final SpotifyMusicProfileDataAccessInterface musicProfileDataAccess;
    private final UserProfileDataAccessInterface userProfileDataAccess;
    private final CompleteSpotifyAuthOutputBoundary presenter;

    public CompleteSpotifyAuthInteractor(SpotifyDataAccessInterface spotifyGateway,
                                         SpotifyAuthTokenDataAccessInterface tokenDataAccess,
                                         SpotifyMusicProfileDataAccessInterface musicProfileDataAccess,
                                         UserProfileDataAccessInterface userProfileDataAccess,
                                         CompleteSpotifyAuthOutputBoundary presenter) {
        this.spotifyGateway = spotifyGateway;
        this.tokenDataAccess = tokenDataAccess;
        this.musicProfileDataAccess = musicProfileDataAccess;
        this.userProfileDataAccess = userProfileDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(CompleteSpotifyAuthInputData completeSpotifyAuthInputData) {
        if (completeSpotifyAuthInputData.getReturnedState() == null
                || completeSpotifyAuthInputData.getReturnedState().isEmpty()
                || !Objects.equals(
                        completeSpotifyAuthInputData.getExpectedState(),
                        completeSpotifyAuthInputData.getReturnedState())) {
            throw new IllegalArgumentException("Spotify authorization state did not match.");
        }

        SpotifyAuthTokens tokens = spotifyGateway.exchangeCodeForAccessTokens(
                completeSpotifyAuthInputData.getCode(), completeSpotifyAuthInputData.getReturnedState());
        try {
            Optional<UserProfile> userProfile = userProfileDataAccess.findByUsername(tokens.getUsername());
            if (!userProfile.isPresent()) {
                throw new SQLException("No profile exists for the Spotify authorization user.");
            }

            tokenDataAccess.save(tokens);
            MusicProfile musicProfile = spotifyGateway.fetchUserMusicProfile(tokens.getAccessToken());
            musicProfileDataAccess.save(tokens.getUsername(), musicProfile, Instant.now());
            UserProfile linkedProfile = userProfile.get();
            linkedProfile.setSpotifyUserId(musicProfile.getUserId());
            userProfileDataAccess.update(tokens.getUsername(), linkedProfile);
            CompleteSpotifyAuthOutputData outputData = new CompleteSpotifyAuthOutputData(
                    musicProfile.getUserId(), musicProfile.getTopTrack(), musicProfile.getTopTrackArtist(),
                    musicProfile.getTopArtist(), musicProfile.getTopGenre());
            presenter.prepareSuccessView(outputData);
        } catch (SQLException e) {
            throw new RuntimeException("Could not save Spotify authorization data.", e);
        }
    }
}
