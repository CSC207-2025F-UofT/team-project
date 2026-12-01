package frameworks.data_access;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import entity.Adopter;
import use_case.adopter_login.AdopterLoginDataAccessInterface;
import use_case.adopter_signup.AdopterSignupDataAccessInterface;

/**
 * Stores adopter accounts on the AWS backend instead of a CSV file.
 * Implements the same interfaces as FileAdopterDataAccessObject,
 * so the signup and login interactors don't change at all.
 *
 * Endpoints (change the paths here if the backend uses different ones):
 *   GET  /adopters/{username}  -> {"username": "...", "passwordHash": "..."}, or 404 if not found
 *   POST /adopters             body {"username": "...", "passwordHash": "..."}
 *
 * Only the hashed password is ever sent; the raw password never leaves the app.
 */
public class ApiAdopterDataAccessObject implements AdopterSignupDataAccessInterface,
        AdopterLoginDataAccessInterface {
    private static final String ADOPTERS_PATH = "/adopters";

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
            apiClient.post(ADOPTERS_PATH, body.toString());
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
            final String json = apiClient.get(ADOPTERS_PATH + "/" + encode(username));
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

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }
}
