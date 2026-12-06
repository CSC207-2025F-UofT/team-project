
package use_case.login;

import entity.User;
import entity.SpotifyConnection;
import use_case.connect_spotify.SpotifyConnectionDataAccessInterface;

/**
 * The Login Interactor.
 */
public class LoginInteractor implements LoginInputBoundary {
    private final LoginUserDataAccessInterface userDataAccessObject;
    private final LoginOutputBoundary loginPresenter;
    private final SpotifyConnectionDataAccessInterface spotifyConnectionDAO;

    /**
     * Constructor used when Spotify connection data access is not provided.
     */
    public LoginInteractor(
            LoginUserDataAccessInterface userDataAccessInterface,
            LoginOutputBoundary loginOutputBoundary) {

        this(userDataAccessInterface, loginOutputBoundary, null);
    }

    /**
     * Constructor used when Spotify connection data access is provided.
     */
    public LoginInteractor(
            LoginUserDataAccessInterface userDataAccessInterface,
            LoginOutputBoundary loginOutputBoundary,
            SpotifyConnectionDataAccessInterface spotifyConnectionDAO) {

        this.userDataAccessObject = userDataAccessInterface;
        this.loginPresenter = loginOutputBoundary;
        this.spotifyConnectionDAO = spotifyConnectionDAO;
    }

    @Override
    public void execute(LoginInputData loginInputData) {
        final String username = loginInputData.getUsername();
        final String password = loginInputData.getPassword();

        if (!userDataAccessObject.existsByName(username)) {
            loginPresenter.prepareFailView(
                    username + ": Account does not exist."
            );
            return;
        }

        final User user = userDataAccessObject.get(username);
        final String storedPassword = user.getPassword();

        if (!password.equals(storedPassword)) {
            loginPresenter.prepareFailView(
                    "Incorrect password for \"" + username + "\"."
            );
            return;
        }

        userDataAccessObject.setCurrentUsername(username);

        String spotifyDisplayName = null;

        if (spotifyConnectionDAO != null) {
            final SpotifyConnection connection =
                    spotifyConnectionDAO.get(user.getId());

            if (connection != null) {
                spotifyDisplayName = connection.getDisplayName();
            }
        }

        final LoginOutputData loginOutputData =
                new LoginOutputData(user.getName(), spotifyDisplayName);

        loginPresenter.prepareSuccessView(loginOutputData);
    }
}
