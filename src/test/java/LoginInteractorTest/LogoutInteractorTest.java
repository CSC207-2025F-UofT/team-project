package LoginInteractorTest;

import org.junit.jupiter.api.Test;
import use_case.Logout.LogoutInputBoundary;
import use_case.Logout.LogoutInteractor;
import use_case.Logout.LogoutOutputBoundary;
import use_case.Logout.LogoutOutputData;
import use_case.Logout.LogoutUserDataAccessInterface;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class LogoutInteractorTest {

    @Test
    void successTest() {
        final LogoutUserDataAccessInterface userRepo =
                new InMemoryLogoutUserDataAccess("Paul");

        LogoutOutputBoundary successPresenter = new LogoutOutputBoundary() {
            @Override
            public void prepareSuccessView(LogoutOutputData user) {
                assertEquals("Paul", user.getUsername());
                assertNull(userRepo.getUsername());
            }
        };

        LogoutInputBoundary interactor =
                new LogoutInteractor(userRepo, successPresenter);
        interactor.execute();
    }

    @Test
    void successWhenNoUserLoggedInTest() {
        InMemoryLogoutUserDataAccess userRepo =
                new InMemoryLogoutUserDataAccess(null);

        LogoutOutputBoundary successPresenter = new LogoutOutputBoundary() {
            @Override
            public void prepareSuccessView(LogoutOutputData user) {
                assertNull(user.getUsername());
                assertNull(userRepo.getUsername());
            }
        };

        LogoutInputBoundary interactor =
                new LogoutInteractor(userRepo, successPresenter);
        interactor.execute();
    }

    private static class InMemoryLogoutUserDataAccess
            implements LogoutUserDataAccessInterface {

        private String currentUsername;

        InMemoryLogoutUserDataAccess(String initialUsername) {
            this.currentUsername = initialUsername;
        }

        @Override
        public String getUsername() {
            return currentUsername;
        }

        @Override
        public void setCurrentUsername(String username) {
            this.currentUsername = username;
        }
    }
}
