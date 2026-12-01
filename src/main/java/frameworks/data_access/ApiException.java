package frameworks.data_access;

import java.io.IOException;

/**
 * Thrown by ApiClient when the server answers with a non-2xx status.
 * Keeps the status code so data access objects can tell
 * "not found" (404) apart from real errors.
 */
public class ApiException extends IOException {
    private final int statusCode;

    public ApiException(int statusCode, String body) {
        super("API error: " + statusCode + " " + body);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public boolean isNotFound() {
        return statusCode == 404;
    }
}
