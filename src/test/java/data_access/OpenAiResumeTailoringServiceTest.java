package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.ai_resume_tailor.TailorResumeAnalysis;
import use_case.ai_resume_tailor.TailorResumeSuggestion;

/** Tests the OpenAI adapter without making real API requests. */
class OpenAiResumeTailoringServiceTest {

  private HttpServer server;
  private final AtomicReference<JSONObject> received = new AtomicReference<>();
  private final AtomicReference<String> authorization = new AtomicReference<>();

  private volatile int responseCode = 200;
  private volatile String responseBody = "{}";

  @BeforeEach
  void startServer() throws IOException {
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);

    server.createContext(
        "/v1/responses",
        exchange -> {
          authorization.set(
              exchange.getRequestHeaders().getFirst("Authorization"));

          String requestText =
              new String(
                  exchange.getRequestBody().readAllBytes(),
                  StandardCharsets.UTF_8);

          received.set(new JSONObject(requestText));

          byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);

          exchange.getResponseHeaders().set(
              "Content-Type", "application/json");
          exchange.sendResponseHeaders(responseCode, bytes.length);

          try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
          }
        });

    server.start();
  }

  @AfterEach
  void stopServer() {
    if (server != null) {
      server.stop(0);
    }
  }

  private OpenAiResumeTailoringService service(String apiKey) {
    URI endpoint =
        URI.create(
            "http://127.0.0.1:"
                + server.getAddress().getPort()
                + "/v1/responses");

    return new OpenAiResumeTailoringService(
        HttpClient.newHttpClient(),
        endpoint,
        apiKey,
        "test-model");
  }

  @Test
  void testSuccessfulAnalysis() {
    String resumeText = "Built a Java web app.";
    String jobDescription = "Experience with Java and SQL.";

    JSONObject validSuggestion =
        new JSONObject()
            .put("originalText", "Built a Java web app.")
            .put("suggestedText", "Built a Java web application.")
            .put("explanation", "Uses clearer terminology.");

    JSONObject invalidSuggestion =
        new JSONObject()
            .put("originalText", "Worked at Google.")
            .put("suggestedText", "Worked at Google using SQL.")
            .put("explanation", "Not supported by the resume.");

    JSONObject analysis =
        new JSONObject()
            .put("matchedSkills", new JSONArray(List.of("Java")))
            .put("missingSkills", new JSONArray(List.of("SQL")))
            .put(
                "suggestions",
                new JSONArray()
                    .put(validSuggestion)
                    .put(invalidSuggestion));

    JSONObject outputText =
        new JSONObject()
            .put("type", "output_text")
            .put("text", analysis.toString());

    JSONObject message =
        new JSONObject()
            .put("type", "message")
            .put("content", new JSONArray().put(outputText));

    responseBody =
        new JSONObject()
            .put("status", "completed")
            .put("output", new JSONArray().put(message))
            .toString();

    final TailorResumeAnalysis result =
        service("test-api-key").analyze(resumeText, jobDescription);

    // Verify the HTTP request.
    JSONObject request = received.get();

    assertEquals("Bearer test-api-key", authorization.get());
    assertEquals("test-model", request.getString("model"));
    assertFalse(request.getBoolean("store"));

    assertTrue(request.getString("input").contains(resumeText));
    assertTrue(request.getString("input").contains(jobDescription));

    JSONObject format =
        request.getJSONObject("text").getJSONObject("format");

    assertEquals("json_schema", format.getString("type"));
    assertTrue(format.getBoolean("strict"));

    // Verify the parsed analysis.
    assertEquals(List.of("Java"), result.getMatchedSkills());
    assertEquals(List.of("SQL"), result.getMissingSkills());

    // Suggestions not based on actual resume text are rejected.
    assertEquals(1, result.getSuggestions().size());

    TailorResumeSuggestion suggestion =
        result.getSuggestions().get(0);

    assertEquals(
        "Built a Java web app.",
        suggestion.getOriginalText());

    assertEquals(
        "Built a Java web application.",
        suggestion.getSuggestedText());

    assertEquals(
        "Uses clearer terminology.",
        suggestion.getExplanation());
  }

  @Test
  void testSuggestionMatchesWrappedPdfText() {
    String original = "Built a Java application.";
    String wrappedResume = "Built a Java\napplication.";
    String normalResume = "Built a Java application.";
    String jobDescription = "Java development experience required.";

    JSONObject validSuggestion =
        new JSONObject()
            .put("originalText", original)
            .put("suggestedText", "Developed a Java application.")
            .put("explanation", "Uses stronger action wording.");

    JSONObject invalidSuggestion =
        new JSONObject()
            .put("originalText", "Worked at Google.")
            .put("suggestedText", "Developed software at Google.")
            .put("explanation", "Not supported by the resume.");

    JSONObject analysis =
        new JSONObject()
            .put("matchedSkills", new JSONArray(List.of("Java")))
            .put("missingSkills", new JSONArray())
            .put(
                "suggestions",
                new JSONArray()
                    .put(validSuggestion)
                    .put(invalidSuggestion));

    JSONObject outputText =
        new JSONObject()
            .put("type", "output_text")
            .put("text", analysis.toString());

    JSONObject message =
        new JSONObject()
            .put("type", "message")
            .put("content", new JSONArray().put(outputText));

    responseBody =
        new JSONObject()
            .put("status", "completed")
            .put("output", new JSONArray().put(message))
            .toString();

    OpenAiResumeTailoringService service = service("test-api-key");

    TailorResumeAnalysis normalResult =
        service.analyze(normalResume, jobDescription);

    TailorResumeAnalysis wrappedResult =
        service.analyze(wrappedResume, jobDescription);

    // Both resume formats should produce the same valid suggestion.
    assertEquals(1, normalResult.getSuggestions().size());
    assertEquals(1, wrappedResult.getSuggestions().size());

    assertEquals(
        original,
        wrappedResult.getSuggestions().get(0).getOriginalText());

    assertEquals(
        "Developed a Java application.",
        wrappedResult.getSuggestions().get(0).getSuggestedText());

    // Unsupported suggestions must still be rejected.
    assertTrue(
        wrappedResult.getSuggestions().stream()
            .noneMatch(
                suggestion ->
                    suggestion.getOriginalText().equals("Worked at Google.")));
  }

  @Test
  void testMissingApiKey() {
    OpenAiResumeTailoringService service = service("");

    IllegalStateException exception =
        assertThrows(
            IllegalStateException.class,
            () -> service.analyze("Resume text", "Job description"));

    assertEquals(
        "OPENAI_API_KEY is not configured.",
        exception.getMessage());

    // No HTTP request should have been made.
    assertNull(received.get());
  }

  @Test
  void testHttpFailure() {
    responseCode = 429;
    responseBody = "{\"error\":{\"message\":\"Rate limited\"}}";

    IllegalStateException exception =
        assertThrows(
            IllegalStateException.class,
            () -> service("test-api-key")
                .analyze("Resume text", "Job description"));

    assertEquals(
        "OpenAI request failed with HTTP 429.",
        exception.getMessage());
  }

  @Test
  void testIncompleteResponse() {
    responseBody =
        new JSONObject()
            .put("status", "incomplete")
            .put("output", new JSONArray())
            .toString();

    IllegalStateException exception =
        assertThrows(
            IllegalStateException.class,
            () -> service("test-api-key")
                .analyze("Resume text", "Job description"));

    assertEquals(
        "OpenAI did not complete the analysis.",
        exception.getMessage());
  }

  @Test
  void testMissingOutputText() {
    responseBody =
        new JSONObject()
            .put("status", "completed")
            .put("output", new JSONArray())
            .toString();

    IllegalStateException exception =
        assertThrows(
            IllegalStateException.class,
            () -> service("test-api-key")
                .analyze("Resume text", "Job description"));

    assertEquals(
        "OpenAI returned no readable analysis.",
        exception.getMessage());
  }

  @Test
  void testNullApiKey() {
    IllegalStateException exception = assertThrows(IllegalStateException.class,
        () -> service(null).analyze("Resume", "Job"));
    assertEquals("OPENAI_API_KEY is not configured.", exception.getMessage());
    assertNull(received.get());
  }

  @Test
  void testInvalidAnalysisInputsDoNotSendRequest() {
    OpenAiResumeTailoringService adapter = service("test-api-key");
    assertThrows(IllegalArgumentException.class, () -> adapter.analyze(null, "Job"));
    assertThrows(IllegalArgumentException.class, () -> adapter.analyze(" ", "Job"));
    assertThrows(IllegalArgumentException.class, () -> adapter.analyze("Resume", null));
    assertThrows(IllegalArgumentException.class, () -> adapter.analyze("Resume", " "));
    assertNull(received.get());
  }

  @Test
  void testMalformedJsonResponse() {
    responseBody = "{not valid JSON";
    IllegalStateException exception = assertThrows(IllegalStateException.class,
        () -> service("test-api-key").analyze("Resume", "Job"));
    assertEquals("OpenAI returned an invalid response.", exception.getMessage());
  }

  @Test
  void testMalformedAnalysisPayload() {
    responseBody = completedResponse("{\"matchedSkills\":[]}");
    IllegalStateException exception = assertThrows(IllegalStateException.class,
        () -> service("test-api-key").analyze("Resume", "Job"));
    assertEquals("OpenAI returned an invalid response.", exception.getMessage());
  }

  @Test
  void testSkipsUnrelatedOutputItemsAndContent() {
    JSONObject analysis = new JSONObject()
        .put("matchedSkills", new JSONArray(List.of("Java")))
        .put("missingSkills", new JSONArray())
        .put("suggestions", new JSONArray());
    JSONArray content = new JSONArray()
        .put("unexpected content")
        .put(new JSONObject().put("type", "other"))
        .put(new JSONObject().put("type", "output_text").put("text", analysis.toString()));
    JSONArray output = new JSONArray()
        .put("unexpected item")
        .put(new JSONObject().put("type", "reasoning"))
        .put(new JSONObject().put("type", "message"))
        .put(new JSONObject().put("type", "message").put("content", content));
    responseBody = new JSONObject().put("status", "completed").put("output", output).toString();

    TailorResumeAnalysis result = service("test-api-key").analyze("Java", "Java required");
    assertEquals(List.of("Java"), result.getMatchedSkills());
    assertTrue(result.getSuggestions().isEmpty());
  }

  @Test
  void testBlankSuggestionsRejectedAndLimitEnforced() {
    JSONArray suggestions = new JSONArray().put(suggestion(" ", "Unsupported"));
    for (int index = 1; index <= 5; index++) {
      suggestions.put(suggestion("Project " + index, "Revised project " + index));
    }
    JSONObject analysis = new JSONObject()
        .put("matchedSkills", new JSONArray())
        .put("missingSkills", new JSONArray())
        .put("suggestions", suggestions);
    responseBody = completedResponse(analysis.toString());

    TailorResumeAnalysis result = service("test-api-key")
        .analyze("Project 1 Project 2 Project 3 Project 4 Project 5", "Projects required");
    assertEquals(4, result.getSuggestions().size());
    for (int index = 0; index < 4; index++) {
      assertEquals("Project " + (index + 1), result.getSuggestions().get(index).getOriginalText());
    }
  }

  @Test
  void testConnectionFailure() {
    OpenAiResumeTailoringService adapter = service("test-api-key");
    server.stop(0);
    server = null;
    IllegalStateException exception = assertThrows(IllegalStateException.class,
        () -> adapter.analyze("Resume", "Job"));
    assertEquals("Could not connect to OpenAI.", exception.getMessage());
    assertTrue(exception.getCause() instanceof IOException);
  }

  @Test
  void testInterruptedRequestPreservesInterruptFlag() {
    OpenAiResumeTailoringService adapter = service("test-api-key");
    Thread.currentThread().interrupt();
    try {
      IllegalStateException exception = assertThrows(IllegalStateException.class,
          () -> adapter.analyze("Resume", "Job"));
      assertEquals("OpenAI analysis was interrupted.", exception.getMessage());
      assertTrue(Thread.currentThread().isInterrupted());
    } finally {
      Thread.interrupted();
    }
  }

  private static JSONObject suggestion(String original, String revised) {
    return new JSONObject().put("originalText", original).put("suggestedText", revised)
        .put("explanation", "Clearer wording");
  }

  private static String completedResponse(String analysis) {
    JSONObject outputText = new JSONObject().put("type", "output_text").put("text", analysis);
    JSONObject message = new JSONObject().put("type", "message")
        .put("content", new JSONArray().put(outputText));
    return new JSONObject().put("status", "completed")
        .put("output", new JSONArray().put(message)).toString();
  }
}
