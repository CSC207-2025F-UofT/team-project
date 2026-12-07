package use_case.connect_spotify;

import data_access.InMemorySpotifyConnectionDataAccessObject;
import data_access.spotify.SpotifyOAuthService;
import entity.SpotifyConnection;
import org.junit.jupiter.api.Test;
import use_case.common.CurrentUserDataAccessInterface;

import static org.junit.jupiter.api.Assertions.*;

class ConnectSpotifyInteractorTest {

    private final CurrentUserDataAccessInterface currentUser =
            () -> "user-123";

    private final InMemorySpotifyConnectionDataAccessObject dao =
            new InMemorySpotifyConnectionDataAccessObject();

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
    void successfulConnectionTest() {

        SpotifyOAuthService oauth = new SpotifyOAuthService("test") {
            @Override
            public SpotifyConnection connect() {
                return createConnection();
            }
        };

        ConnectSpotifyOutputBoundary presenter =
                new ConnectSpotifyOutputBoundary() {
                    @Override
                    public void prepareSuccessView(String name) {
                        assertEquals("Paul", name);
                    }

                    @Override
                    public void prepareFailView(String error) {
                        fail("Connection should succeed.");
                    }
                };

        ConnectSpotifyInteractor interactor =
                new ConnectSpotifyInteractor(
                        currentUser, dao, oauth, presenter);

        interactor.execute();

        assertEquals(
                "Paul",
                dao.get("user-123").getDisplayName());
    }

    @Test
    void existingConnectionDoesNotAuthenticateAgainTest() {

        SpotifyConnection existing = createConnection();
        dao.save("user-123", existing);

        SpotifyOAuthService oauth = new SpotifyOAuthService("test") {
            @Override
            public SpotifyConnection connect() {
                fail("Should reuse existing connection.");
                return null;
            }
        };

        ConnectSpotifyOutputBoundary presenter =
                new ConnectSpotifyOutputBoundary() {
                    @Override
                    public void prepareSuccessView(String name) {
                        assertEquals("Paul", name);
                    }

                    @Override
                    public void prepareFailView(String error) {
                        fail("Connection should succeed.");
                    }
                };

        ConnectSpotifyInteractor interactor =
                new ConnectSpotifyInteractor(
                        currentUser, dao, oauth, presenter);

        interactor.execute();
    }

    @Test
    void noLoggedInUserTest() {

        CurrentUserDataAccessInterface noUser = () -> null;

        SpotifyOAuthService oauth =
                new SpotifyOAuthService("test");

        ConnectSpotifyOutputBoundary presenter =
                new ConnectSpotifyOutputBoundary() {
                    @Override
                    public void prepareSuccessView(String name) {
                        fail("Should not connect.");
                    }

                    @Override
                    public void prepareFailView(String error) {
                        assertEquals(
                                "No Music Explorer user is currently logged in.",
                                error);
                    }
                };

        ConnectSpotifyInteractor interactor =
                new ConnectSpotifyInteractor(
                        noUser, dao, oauth, presenter);

        interactor.execute();

        assertNull(dao.get("user-123"));
    }
}
