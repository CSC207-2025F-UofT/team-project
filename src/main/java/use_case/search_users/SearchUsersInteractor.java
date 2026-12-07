package use_case.search_users;

import java.util.ArrayList;
import java.util.List;

/** The search rules: find users by the start of their username, never suggesting yourself. */
public class SearchUsersInteractor {
    private static final int MAX_RESULTS = 20;

    private final SearchUsersDataAccessInterface userDataAccess;

    public SearchUsersInteractor(SearchUsersDataAccessInterface userDataAccess) {
        this.userDataAccess = userDataAccess;
    }

    /**
     * Finds users whose username starts with the query (case doesn't matter).
     * @throws IllegalArgumentException if the query is empty
     */
    public List<String> execute(String currentUsername, String query) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Type part of a username to search");
        }
        String prefix = query.trim().toLowerCase();
        List<String> matches = new ArrayList<>(userDataAccess.findUsernamesStartingWith(prefix, MAX_RESULTS));
        matches.remove(currentUsername);
        return matches;
    }
}
