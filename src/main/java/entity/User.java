package entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A registered user and the results they have saved.
 */
public class User {
    private final String username;
    private final String password;
    private final List<EphemerisData> savedQueries;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.savedQueries = new ArrayList<>();
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    /**
     * Gets the user's saved observations.
     * @return An unmodifiable list of saved observations.
     */
    public List<EphemerisData> getSavedQueries() {
        return Collections.unmodifiableList(savedQueries);
    }

    /**
     * Adds an observation to the user's saved observations.
     * @param result The observation to be saved.
     */
    public void saveQuery(EphemerisData result) {
        savedQueries.add(result);
    }

    /**
     * Removes an observation from the user's saved observations.
     * @param result The observation to be removed.
     */
    public void removeQuery(EphemerisData result) {
        savedQueries.remove(result);
    }
}