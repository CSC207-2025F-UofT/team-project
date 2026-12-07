package frameworks.data_access;

import java.io.IOException;
import java.io.UncheckedIOException;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import entity.Adopter;
import use_case.AdopterDataAccessInterface;

/**
 * Stores adopter accounts on the AWS backend instead of a CSV file.
 * Implements AdopterDataAccessInterface, just like FileAdopterDataAccessObject,
 * so the signup and login interactors don't change at all.
 *
 * Endpoints (change the paths here if the backend uses different ones):
 *   GET  /adopters/{username}  -> {"username": "...", "passwordHash": "..."}, or 404 if not found
 *   POST /adopters             body {"username": "...", "passwordHash": "..."}
 *
 * Only the hashed password is ever sent; the raw password never leaves the app.
 */
public class ApiAdopterDataAccessObject implements AdopterDataAccessInterface {
    private static final String SIGNUP_PATH = "/auth/signup";
    private static final String LOGIN_PATH = "/auth/login";

    private final ApiClient apiClient;

    public ApiAdopterDataAccessObject(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    @Override
    public boolean existsByUsername(String username) {
        return fetch(username) != null;
    }

    @Override
    public Adopter get(String username) {
        return fetch(username);
    }

    @Override
    public void save(Adopter adopter) {
        final JsonObject body = new JsonObject();
        body.addProperty("username", adopter.getUsername());
        body.addProperty("passwordHash", adopter.getPasswordHash());
        try {
            apiClient.post(SIGNUP_PATH, body.toString());
        }
        catch (IOException e) {
            throw new UncheckedIOException("Could not save adopter " + adopter.getUsername(), e);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while saving adopter", e);
        }
    }

    /** Returns the adopter, or null if the server says it doesn't exist (404). */
    private Adopter fetch(String username) {
        try {
            final JsonObject body = new JsonObject();
            body.addProperty("username", username);
            final String json = apiClient.post(LOGIN_PATH, body.toString());
            final JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
            return new Adopter(obj.get("username").getAsString(),
                    obj.get("passwordHash").getAsString());
        }
        catch (ApiException e) {
            if (e.isNotFound()) {
                return null;
            }
            throw new UncheckedIOException("Could not load adopter " + username, e);
        }
        catch (IOException e) {
            throw new UncheckedIOException("Could not load adopter " + username, e);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while loading adopter", e);
        }
    }
}
