package use_case.disconnect_spotify;

import entity.SpotifyConnection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.common.CurrentUserDataAccessInterface;
import use_case.connect_spotify.SpotifyConnectionDataAccessInterface;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DisconnectSpotifyInteractorTest {

    private FakeSpotifyConnectionDataAccessObject dao;

    @BeforeEach
    void setUp() {
        dao = new FakeSpotifyConnectionDataAccessObject();
    }

    private SpotifyConnection createConnection() {
        return new SpotifyConnection(
                "spotify-123",
                "Paul",
                "access-token",
                "refresh-token",
                System.currentTimeMillis() + 3600000,
                "user-read-private"
        );
    }

    @Test
    void successfulDisconnectionTest() {

        dao.save("user-123", createConnection());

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
                        fail("Disconnection should succeed: " + error);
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
                        fail("Disconnecting should succeed even without an existing connection.");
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

        dao.save("user-123", createConnection());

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

        // The connection should remain untouched.
        assertNotNull(dao.get("user-123"));
    }

    private static class FakeSpotifyConnectionDataAccessObject
            implements SpotifyConnectionDataAccessInterface {

        private final Map<String, SpotifyConnection> connections =
                new HashMap<>();

        @Override
        public void save(
                String userId, SpotifyConnection connection) {
            connections.put(userId, connection);
        }

        @Override
        public SpotifyConnection get(String userId) {
            return connections.get(userId);
        }

        @Override
        public void delete(String userId) {
            connections.remove(userId);
        }
    }
}
