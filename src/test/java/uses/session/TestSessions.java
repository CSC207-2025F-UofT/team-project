package uses.session;

import entity.User;

/** Builds sessions for interactor tests. */
public final class TestSessions {
    private TestSessions() {
    }

    /**
     * Makes a session with the given user logged in.
     *
     * @param user the user to log in
     * @return the session
     */
    public static UserSession loggedIn(User user) {
        UserSession session = new UserSession();
        session.logIn(user);
        return session;
    }
}
