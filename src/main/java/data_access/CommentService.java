package data_access;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import use_case.monitoring.AiCommentService;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class CommentService implements AiCommentService {
    // TODO: Fill in the url.
    private static final String BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/";
    private static final String DEFAULT_MODEL = "gemini-3.5-flash";

    private final HttpClient client = HttpClient.newHttpClient();
    private final String apiKey;
    private final String model;

    public CommentService() {
        apiKey = System.getenv("GEMINI_API_KEY");

        String environmentModel = System.getenv("GEMINI_MODEL");

        if (environmentModel == null || environmentModel.isBlank()) {
            model = DEFAULT_MODEL;
        }
        else {
            model = environmentModel;
        }
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("GEMINI_API_KEY is not configured.");
        }
    }

    @Override
    public String getComment(String markdownPrompt) {
        JsonObject requestBody = new JsonObject();

        JsonArray contents = new JsonArray();
        JsonObject content = new JsonObject();
        JsonArray parts = new JsonArray();
        JsonObject textPart = new JsonObject();

        textPart.addProperty("text", "You are a study-planning assistant. "
                        + "Give exactly two short, simple, and encouraging sentences. "
                        + "Prioritize overdue tasks first.\n\n"
                        + markdownPrompt
        );

        parts.add(textPart);
        content.add("parts", parts);
        contents.add(content);
        requestBody.add("contents", contents);

        String url = BASE_URL + model + ":generateContent";

        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).
                header("Content-Type", "application/json").header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString())).build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("Gemini API returned HTTP " + response.statusCode());
            }

            return getResponseText(response.body());
        }
        catch (InterruptedException exception) {
            Thread.currentThread().interrupt();

            throw new IllegalStateException("Gemini API request was interrupted.", exception);
        }
        catch (IOException exception) {
            throw new IllegalStateException("Could not call the Gemini API.", exception);
        }
    }

    private String getResponseText(String responseBody) {
        JsonObject response = JsonParser.parseString(responseBody).getAsJsonObject();

        JsonArray candidates = response.getAsJsonArray("candidates");

        if (candidates == null || candidates.size() == 0) {
            throw new IllegalStateException("Gemini API returned no response candidates.");
        }

        JsonObject candidate = candidates.get(0).getAsJsonObject();

        JsonObject content = candidate.getAsJsonObject("content");

        JsonArray parts = content.getAsJsonArray("parts");

        StringBuilder comment = new StringBuilder();

        for (JsonElement element : parts) {
            JsonObject part = element.getAsJsonObject();

            if (part.has("text")) {
                comment.append(part.get("text").getAsString());
            }
        }

        if (comment.length() == 0) {
            throw new IllegalStateException("Gemini API returned no text.");
        }

        return comment.toString();
    }
}
