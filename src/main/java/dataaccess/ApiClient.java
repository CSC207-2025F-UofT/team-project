package dataaccess;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import usecase.shared.StockDataUnavailableException;

/**
 * Sends GET requests to one stock data service and returns the response body.
 *
 * <p>The API key goes in a request header, never in the URL, so it can't end up in an error
 * message or a log. Every failure (no network, a timeout, a rejected key, too many requests or
 * any other non-2xx answer) becomes a {@link StockDataUnavailableException} that names the
 * service and the path but not the key. A non-2xx answer is an {@link HttpStatusException},
 * which also keeps the status and body.
 */
final class ApiClient {

  private final OkHttpClient http;
  private final String service;
  private final HttpUrl baseUrl;
  private final String keyHeader;
  private final String keyValue;

  /**
   * Creates a client for one service.
   *
   * @param http the HTTP client; share one between services so they reuse connections
   * @param service the service's name for error messages, e.g. "Finnhub"
   * @param baseUrl the address every path is added to, e.g. {@code https://finnhub.io/api/v1}
   * @param keyHeader the header the service reads the API key from
   * @param keyValue the header's value, the key with any prefix the service wants
   * @throws IllegalArgumentException if {@code baseUrl} isn't an http or https address
   */
  ApiClient(
      OkHttpClient http, String service, String baseUrl, String keyHeader, String keyValue) {
    this.http = Objects.requireNonNull(http, "http");
    this.service = Objects.requireNonNull(service, "service");
    this.baseUrl = HttpUrl.get(Objects.requireNonNull(baseUrl, "baseUrl"));
    this.keyHeader = Objects.requireNonNull(keyHeader, "keyHeader");
    this.keyValue = Objects.requireNonNull(keyValue, "keyValue");
  }

  /**
   * Creates the HTTP client the app shares between services: 5 seconds to connect, 15 to read,
   * and 30 for a whole request, so a slow service fails instead of freezing a screen.
   *
   * @return a new HTTP client
   */
  static OkHttpClient defaultHttpClient() {
    return new OkHttpClient.Builder()
        .connectTimeout(Duration.ofSeconds(5))
        .readTimeout(Duration.ofSeconds(15))
        .callTimeout(Duration.ofSeconds(30))
        .build();
  }

  /**
   * Sends a GET request and returns the body.
   *
   * @param path the path after the base address, e.g. {@code quote} or {@code stock/profile2}
   * @param query the query parameters, which are URL-encoded here
   * @return the response body, as text
   * @throws HttpStatusException if the answer isn't 2xx; it keeps the status and body
   * @throws StockDataUnavailableException if the request fails
   */
  String get(String path, Map<String, String> query) throws StockDataUnavailableException {
    HttpUrl.Builder url = baseUrl.newBuilder().addPathSegments(path);
    query.forEach(url::addQueryParameter);
    Request request = new Request.Builder().url(url.build()).header(keyHeader, keyValue).get()
        .build();
    String what = service + " /" + path;

    try (Response response = http.newCall(request).execute()) {
      ResponseBody body = response.body();
      String text = body == null ? "" : body.string();
      if (!response.isSuccessful()) {
        throw new HttpStatusException(
            what + " failed: " + reason(response.code()), response.code(), text);
      }
      return text;
    } catch (IOException e) {
      throw new StockDataUnavailableException(
          what + " failed: could not reach " + service + " (" + e.getMessage() + ")", e);
    }
  }

  /** Says what an unsuccessful HTTP status means for the user. */
  private String reason(int code) {
    return switch (code) {
      case 401 -> service + " rejected the API key (HTTP 401)";
      case 403 -> service + " refused the request; the key may not cover it (HTTP 403)";
      case 429 -> service + " is out of requests for now (HTTP 429)";
      default -> service + " answered HTTP " + code;
    };
  }
}
