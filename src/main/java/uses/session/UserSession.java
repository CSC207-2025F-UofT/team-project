package uses.session;

import entity.User;

/**
 * Holds the user who is logged in. Login and signup put the user here; the outfit use cases
 * read it, because they are created at startup before anyone has logged in.
 */
public final class UserSession {
    private User currentUser;

    /**
     * Makes the given user the logged-in user.
     *
     * @param user the user who just logged in or signed up
     * @throws IllegalArgumentException if user is null
     */
    public synchronized void logIn(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        this.currentUser = user;
    }

    /** Forgets the logged-in user. */
    public synchronized void logOut() {
        this.currentUser = null;
    }

    /**
     * Whether a user is logged in.
     *
     * @return true if a user is logged in
     */
    public synchronized boolean isLoggedIn() {
        return currentUser != null;
    }

    /**
     * Returns the logged-in user. The outfit screens are only reachable after login, so a
     * missing user is a programming error rather than something the user can cause.
     *
     * @return the logged-in user
     * @throws IllegalStateException if no user is logged in
     */
    public synchronized User getCurrentUser() {
        if (currentUser == null) {
            throw new IllegalStateException("No user is logged in");
        }
        return currentUser;
    }
}
