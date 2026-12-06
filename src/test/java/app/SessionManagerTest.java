
package app;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SessionManagerTest {

    @Test
    void initiallyLoggedOut() {
        SessionManager session = new SessionManager();

        assertFalse(session.isLoggedIn());
        assertNull(session.getUserId());
        assertNull(session.getUsername());
    }

    @Test
    void successfulLogin() {
        SessionManager session = new SessionManager();

        session.login("user-1", "testuser");

        assertTrue(session.isLoggedIn());
        assertEquals("user-1", session.getUserId());
        assertEquals("testuser", session.getUsername());
    }

    @Test
    void successfulLogout() {
        SessionManager session = new SessionManager();

        session.login("user-1", "testuser");
        session.logout();

        assertFalse(session.isLoggedIn());
        assertNull(session.getUserId());
        assertNull(session.getUsername());
    }

    @Test
    void differentUserAfterLogout() {
        SessionManager session = new SessionManager();

        session.login("user-1", "alice");
        session.logout();
        session.login("user-2", "bob");

        assertTrue(session.isLoggedIn());
        assertEquals("user-2", session.getUserId());
        assertEquals("bob", session.getUsername());
    }
}
