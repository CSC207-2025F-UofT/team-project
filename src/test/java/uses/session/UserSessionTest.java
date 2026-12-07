package uses.session;

import entity.User;
import entity.UserFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserSessionTest {
    private final User alice = new UserFactory().register("alice", "secret");

    @Test
    void newSessionHasNoUser() {
        UserSession session = new UserSession();

        assertFalse(session.isLoggedIn());
        assertThrows(IllegalStateException.class, session::getCurrentUser);
    }

    @Test
    void logInStoresTheUser() {
        UserSession session = new UserSession();

        session.logIn(alice);

        assertTrue(session.isLoggedIn());
        assertSame(alice, session.getCurrentUser());
    }

    @Test
    void logOutForgetsTheUser() {
        UserSession session = new UserSession();
        session.logIn(alice);

        session.logOut();

        assertFalse(session.isLoggedIn());
    }

    @Test
    void nullUserIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new UserSession().logIn(null));
    }
}
