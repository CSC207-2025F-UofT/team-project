package frameworks.data_access;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.io.IOException;
import java.time.Duration;

public class ApiClient {

    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final HttpClient client;
    private final String baseUrl;

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.client = HttpClient.newBuilder()
                .connectTimeout(TIMEOUT)
                .build();
    }

    public String get(String path)
            throws IOException, InterruptedException {

        HttpRequest request = newRequest(path)
                .GET()
                .build();
        return send(request);
    }

    /** Sends a JSON body with POST, e.g. to create a new adopter or pet. */
    public String post(String path, String jsonBody)
            throws IOException, InterruptedException {

        HttpRequest request = newRequest(path)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
        return send(request);
    }

    /**
     * Sends a PATCH request to update an existing resource.
     */
    public String patch(String path, String jsonBody)
            throws IOException, InterruptedException {

        HttpRequest request = newRequest(path)
                .header("Content-Type", "application/json")
                .method("PATCH",
                        HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        return send(request);
    }

    /** Sends a DELETE, e.g. to remove a pet. */
    public String delete(String path)
            throws IOException, InterruptedException {

        HttpRequest request = newRequest(path)
                .DELETE()
                .build();
        return send(request);
    }

    public String delete(
            String path,
            String headerName,
            String headerValue
    ) throws IOException, InterruptedException {

        HttpRequest request = newRequest(path)
                .header(headerName, headerValue)
                .DELETE()
                .build();

        return send(request);
    }


    public String getAsAdmin(String path)
            throws IOException, InterruptedException {
        return send(newAdminRequest(path)
                .GET()
                .build());
    }

    public String patchAsAdmin(String path, String jsonBody)
            throws IOException, InterruptedException {
        return send(newAdminRequest(path)
                .header("Content-Type", "application/json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(jsonBody))
                .build());
    }

    public String deleteAsAdmin(String path)
            throws IOException, InterruptedException {
        return send(newAdminRequest(path)
                .DELETE()
                .build());
    }

    private HttpRequest.Builder newAdminRequest(String path) {
        String adminToken = System.getenv("ADMIN_API_TOKEN");

        if (adminToken == null || adminToken.isBlank()) {
            throw new IllegalStateException("Admin API token is not configured.");
        }

        return newRequest(path)
                .header("Authorization", "Bearer " + adminToken);
    }

    private HttpRequest.Builder newRequest(String path) {
        return HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .timeout(TIMEOUT)
                .header("Accept", "application/json");
    }

    private String send(HttpRequest request)
            throws IOException, InterruptedException {

        HttpResponse<String> response =
                client.send(request,
                        HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() < 200 ||
                response.statusCode() >= 300) {
            throw new ApiException(response.statusCode(), response.body());
        }

        return response.body();
    }
}
