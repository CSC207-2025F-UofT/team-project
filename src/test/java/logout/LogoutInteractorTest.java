package logout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import use_case.Logout.LogoutInputBoundary;
import use_case.Logout.LogoutInteractor;
import use_case.Logout.LogoutOutputBoundary;
import use_case.Logout.LogoutUserDataAccessInterface;

/**
 * Tests for the Logout use case interactor.
 */
class LogoutInteractorTest {

    @Test
    void successTest() {
        final LogoutUserDataAccessInterface userRepo =
                new InMemoryLogoutUserDataAccess("Paul");

        final LogoutOutputBoundary successPresenter = user -> {
            assertEquals("Paul", user.getUsername());
            assertNull(userRepo.getUsername());
        };

        final LogoutInputBoundary interactor =
                new LogoutInteractor(userRepo, successPresenter);
        interactor.execute();
    }

    @Test
    void successWhenNoUserLoggedInTest() {
        final InMemoryLogoutUserDataAccess userRepo =
                new InMemoryLogoutUserDataAccess(null);

        final LogoutOutputBoundary successPresenter = user -> {
            assertNull(user.getUsername());
            assertNull(userRepo.getUsername());
        };

        final LogoutInputBoundary interactor =
                new LogoutInteractor(userRepo, successPresenter);
        interactor.execute();
    }

    /**
     * In-memory data access implementation for testing logout.
     */
    private static final class InMemoryLogoutUserDataAccess
            implements LogoutUserDataAccessInterface {

        /**
         * Currently logged-in username in memory.
         */
        private String currentUsername;

        InMemoryLogoutUserDataAccess(final String initialUsername) {
            this.currentUsername = initialUsername;
        }

        @Override
        public String getUsername() {
            return currentUsername;
        }

        @Override
        public void setCurrentUsername(final String username) {
            this.currentUsername = username;
        }
    }
}
