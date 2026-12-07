
package use_case.disconnect_spotify;

import data_access.InMemorySpotifyConnectionDataAccessObject;
import entity.SpotifyConnection;
import org.junit.jupiter.api.Test;
import use_case.common.CurrentUserDataAccessInterface;

import static org.junit.jupiter.api.Assertions.*;

class DisconnectSpotifyInteractorTest {

    @Test
    void successfulDisconnectionTest() {

        InMemorySpotifyConnectionDataAccessObject dao =
                new InMemorySpotifyConnectionDataAccessObject();

        SpotifyConnection connection =
                new SpotifyConnection(
                        "spotify-123",
                        "Paul",
                        "access-token",
                        "refresh-token",
                        System.currentTimeMillis() + 3600000,
                        "user-read-private"
                );

        dao.save("user-123", connection);

        CurrentUserDataAccessInterface currentUser =
                () -> "user-123";

        DisconnectSpotifyOutputBoundary presenter =
                new DisconnectSpotifyOutputBoundary() {
                    @Override
                    public void prepareSuccessView() {
                        assertNull(dao.get("user-123"));
                    }

                    @Override
                    public void prepareFailView(String error) {
                        fail("Disconnection should succeed.");
                    }
                };

        DisconnectSpotifyInteractor interactor =
                new DisconnectSpotifyInteractor(
                        currentUser, dao, presenter);

        interactor.execute();

        assertNull(dao.get("user-123"));
    }

    @Test
    void disconnectWithoutConnectionTest() {

        InMemorySpotifyConnectionDataAccessObject dao =
                new InMemorySpotifyConnectionDataAccessObject();

        CurrentUserDataAccessInterface currentUser =
                () -> "user-123";

        DisconnectSpotifyOutputBoundary presenter =
                new DisconnectSpotifyOutputBoundary() {
                    @Override
                    public void prepareSuccessView() {
                        assertNull(dao.get("user-123"));
                    }

                    @Override
                    public void prepareFailView(String error) {
                        fail("Disconnecting should be safe.");
                    }
                };

        DisconnectSpotifyInteractor interactor =
                new DisconnectSpotifyInteractor(
                        currentUser, dao, presenter);

        interactor.execute();

        assertNull(dao.get("user-123"));
    }

    @Test
    void noLoggedInUserTest() {

        InMemorySpotifyConnectionDataAccessObject dao =
                new InMemorySpotifyConnectionDataAccessObject();

        CurrentUserDataAccessInterface noUser = () -> null;

        DisconnectSpotifyOutputBoundary presenter =
                new DisconnectSpotifyOutputBoundary() {
                    @Override
                    public void prepareSuccessView() {
                        fail("Should not disconnect.");
                    }

                    @Override
                    public void prepareFailView(String error) {
                        assertEquals(
                                "No Music Explorer user is currently logged in.",
                                error);
                    }
                };

        DisconnectSpotifyInteractor interactor =
                new DisconnectSpotifyInteractor(
                        noUser, dao, presenter);

        interactor.execute();
    }
}
