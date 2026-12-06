package frameworks.data_access;

import java.io.IOException;

/**
 * Thrown by ApiClient when the server answers with a non-2xx status.
 * Keeps the status code so data access objects can tell
 * "not found" (404) apart from real errors.
 */
public class ApiException extends IOException {
    private final int statusCode;

    //to preserve the original response body to display messages like Adopter not found. instead of a generic API error.
    private final String responseBody;

    public ApiException(int statusCode, String body) {
        super("API error: " + statusCode + " " + body);
        this.statusCode = statusCode;
        this.responseBody = body;
    }

    public String getResponseBody() {
        return responseBody;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public boolean isNotFound() {
        return statusCode == 404;
    }
}
