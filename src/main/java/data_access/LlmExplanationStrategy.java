package data_access;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Shared HTTP and prompt-building behaviour for LLM explanation strategies. All
 * {@code java.net.http} usage stays in this layer so the use-case and entity layers remain
 * free of any framework or network dependency.
 */
public abstract class LlmExplanationStrategy {
  /** Network timeout for one explanation request. */
  private static final Duration TIMEOUT = Duration.ofSeconds(30);
  /** Maximum error-body characters echoed into an exception message. */
  private static final int MAX_ERROR_BODY = 200;

  /** One shared client is safe for concurrent use. */
  private final HttpClient client = HttpClient.newHttpClient();

  /**
   * Builds the prompt sent to the model.
   *
   * @param noteText the annotation to explain
   * @param pageContext the page text used as context
   * @return the prompt text
   */
  protected String buildPrompt(final String noteText, final String pageContext) {
    final StringBuilder prompt = new StringBuilder();
    prompt.append("You are a study assistant. Explain the student's annotation clearly and ");
    prompt.append("concisely, using the page text as context when it is relevant.\n\n");
    prompt.append("Annotation:\n").append(noteText).append("\n\n");
    prompt.append("Page text (context):\n");
    prompt.append(pageContext == null || pageContext.isBlank() ? "(not available)" : pageContext);
    return prompt.toString();
  }

  /**
   * Performs an HTTP POST and returns the response body, throwing on a non-2xx status.
   *
   * @param url the endpoint
   * @param authorization the Authorization header value, or null to omit it
   * @param jsonBody the request body
   * @return the response body
   * @throws IOException on a transport or HTTP error
   * @throws InterruptedException if the request is interrupted
   */
  protected String post(
      final String url, final String authorization, final String jsonBody)
      throws IOException, InterruptedException {
    final HttpRequest.Builder builder =
        HttpRequest.newBuilder(URI.create(url))
            .timeout(TIMEOUT)
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(jsonBody));
    if (authorization != null) {
      builder.header("Authorization", authorization);
    }
    final HttpResponse<String> response =
        client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    if (response.statusCode() / 100 != 2) {
      final String body = response.body();
      final String detail =
          body == null ? "" : body.substring(0, Math.min(body.length(), MAX_ERROR_BODY));
      throw new IOException("HTTP " + response.statusCode() + " " + detail);
    }
    return response.body();
  }
}
