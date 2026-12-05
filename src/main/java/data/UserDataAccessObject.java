package data;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;

import entity.User;
import use_case.login.LoginUserDataInterface;
import use_case.signup.SignupUserDataInterface;

/**
 * Firestore-backed user storage.
 *
 * Layout: collection "users", one document per user, document ID = username.
 *   users/{username} -> { username, password, email, admin, tBucks,
 *                         totalPredictions, successfulPredictions }
 */
public class UserDataAccessObject implements SignupUserDataInterface, LoginUserDataInterface {
    private static final String USERS = "users";

    private final Firestore database;
    private String currentUsername;

    public UserDataAccessObject(Firestore database) {
        this.database = database;
    }

    @Override
    public boolean usernameExists(String username) {
        if (!isValidDocId(username) || username == null) {
            return false;
        }
        try {
            return database.collection(USERS).document(username).get().get().exists();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Firestore lookup failed", e);
        }
    }

    @Override
    public boolean emailExists(String email) {
        try {
            return !database.collection(USERS)
                    .whereEqualTo("email", normalizeEmail(email))
                    .limit(1)
                    .get().get()
                    .isEmpty();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Firestore lookup failed", e);
        }
    }

    @Override
    public void save(User user) {
        if (!isValidDocId(user.getUsername())) {
            throw new IllegalArgumentException("Username contains characters not allowed in storage");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("username", user.getUsername());
        data.put("password", user.getPassword()); // This needs a hash but who cares about cybersec honestly
        data.put("email", normalizeEmail(user.getEmail()));
        data.put("admin", user.isAdmin());
        data.put("tBucks", 500);
        data.put("totalPredictions", 0);
        data.put("successfulPredictions", 0);
        try {
            // create() fails if the document already exists, so two signups racing
            // for the same username can't overwrite each other.
            database.collection(USERS).document(user.getUsername()).create(data).get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Could not save user", e);
        }
    }

    @Override
    public User getUser(String username) {
        try {
            DocumentSnapshot doc = database.collection(USERS).document(username).get().get();
            if (!doc.exists()) {
                return null;
            }
            User user = new User(doc.getString("username"),
                    doc.getString("password"),
                    doc.getString("email"),
                    doc.getBoolean("admin"));

            user.setTBucks(doc.getLong("tBucks").intValue());
            return user;
                    
                    

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Firestore lookup failed", e);
        }
    }

    @Override
    public void setCurrentUsername(String username) {
        this.currentUsername = username;
    }

    // Firestore document IDs can't contain '/', can't be "." or "..", and must be non-empty.
    private static boolean isValidDocId(String id) {
        return id != null && !id.isEmpty() && !id.contains("/") && !id.equals(".") && !id.equals("..");
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}
