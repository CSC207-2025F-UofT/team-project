package data_access;

import entities.Tutor;
import entities.User;
import use_case.profile_creation.ProfileUserDataAccessInterface;

import java.util.HashMap;
import java.util.Map;

/**
 * In-memory implementation of the DAO for storing user data. This implementation does
 * NOT persist data between runs of the program.
 */
public class InMemoryUserDataAccessObject implements ProfileUserDataAccessInterface {

    private final Map<String, Tutor> tutors = new HashMap<>();
    private final Map<String, User> users = new HashMap<>();

    private String currentUsername;
    private String password;

    public java.util.Collection<Tutor> getAllTutors() {
        return tutors.values();
    }

    @Override
    public boolean existsByName(String identifier) {
        return tutors.containsKey(identifier);
    }

    @Override
    public void save(Tutor tutor) {
        tutors.put(tutor.getTutorName(), tutor);
    }

    @Override
    public String getCurrentUsername() {
        return currentUsername;
    }

    @Override
    public String getPassword() {
        return password;
    }
}
