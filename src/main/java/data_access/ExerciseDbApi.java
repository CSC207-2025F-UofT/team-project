package data_access;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import use_case.exercise.ExerciseCatalogGateway;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

public class ExerciseDbApi implements ExerciseCatalogGateway {
    private static final String BASE_URL =
            "https://oss.exercisedb.dev/api/v1/exercises";

    private final HttpClient client;

    public ExerciseDbApi() {
        this.client = HttpClient.newHttpClient();
    }

    private String fetchExercises(String url) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
            if (response.statusCode() == 200) {
                return response.body();
            } else {
                throw new RuntimeException(
                        "ExerciseDB request failed: HTTP " + response.statusCode()
                );
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to fetch exercises.", e);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Exercise request interrupted.", e);
        }
    }

    List<String> getResponseNames(String json) {
        JsonObject response = JsonParser.parseString(json).getAsJsonObject();
        JsonArray exercises = response.getAsJsonArray("data");

        List<String> names = new ArrayList<>();

        for (JsonElement element : exercises) {
            JsonObject exercise = element.getAsJsonObject();
            names.add(exercise.get("name").getAsString());
        }
        return names;
    }

    @Override
    public List<String> searchExercises(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }

        String encodedQuery = URLEncoder.encode(
                query, StandardCharsets.UTF_8
        );

        String searchUrl = BASE_URL + "/search?search=" + encodedQuery;

        String json = fetchExercises(searchUrl);

        return getResponseNames(json);
    }
}
