package frameworks_and_drivers.data_access;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.io.IOException;

import interface_adapter.data_access.FileAccessInterface;
import interface_adapter.data_access.GitHubFile;
import org.json.JSONArray;
import org.json.JSONObject;

public class GitHubAPI implements FileAccessInterface {
    private final HttpClient client;
    private final String token;
    private final String repositoryUrl;

    public GitHubAPI() {
        this.client = HttpClient.newHttpClient();
        this.token = System.getenv("GITHUB_TOKEN");

        if (token == null || token.isBlank()) {
            throw new IllegalStateException("GitHub token missing");
        }

        this.repositoryUrl = System.getenv("GITHUB_URL");
    }

    private HttpRequest.Builder createRequest(String path) {
        return HttpRequest.newBuilder()
                .uri(URI.create(repositoryUrl + path))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/vnd.github+json")
                .header("X-GitHub-Api-Version", "2026-03-10");
    }

    public GitHubFile readFile(String path) {
        HttpRequest request = createRequest(path)
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {
                throw new IllegalStateException(
                        "Reading failed: " + response.statusCode()
                );
            }
            JSONObject responseJson = new JSONObject(response.body());

            String sha = responseJson.getString("sha");

            String encodedContent = responseJson.getString("content");

            byte[] decodedContent = Base64.getMimeDecoder().decode(encodedContent);

            JSONArray content = new JSONArray(
                    new String(decodedContent, StandardCharsets.UTF_8)
            );

            return new GitHubFile(content, sha, path);
        }
        catch (IOException e) {
            throw new IllegalStateException("Request failed", e);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Request interrupted", e);
        }
    }

    public void writeFile(String message, GitHubFile gitHubFile) {

        String content = gitHubFile.getContent().toString(4);

        String encodedContent = Base64.getEncoder().encodeToString(
                content.getBytes(StandardCharsets.UTF_8)
        );

        JSONObject body = new JSONObject();

        body.put("message", message);
        body.put("content", encodedContent);
        body.put("sha", gitHubFile.getSha());

        String path = gitHubFile.getPath();

        HttpRequest request = createRequest(path)
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        try {
            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {
                throw new IllegalStateException(
                        "Writing failed: " + response.statusCode()
                );
            }
        }
        catch (IOException e) {
            throw new IllegalStateException("Request failed", e);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Request interrupted", e);
        }
    }
}
