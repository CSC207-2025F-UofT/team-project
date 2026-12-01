package dataaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.junit.jupiter.api.Test;
import usecase.shared.StockDataUnavailableException;

/**
 * Answers requests with an interceptor instead of a server, so these tests never touch the
 * network.
 */
class ApiClientTest {

  private static final String KEY = "secret-key";

  private final List<Request> sent = new ArrayList<>();

  // ---- successful requests ----

  @Test
  void get_ok_returnsTheBody() throws StockDataUnavailableException {
    // Inputs
    ApiClient client = client(answering(200, "{\"c\":348.91}"));

    // Action / Assertion
    assertEquals("{\"c\":348.91}", client.get("quote", Map.of("symbol", "AAPL")));
  }

  @Test
  void get_buildsTheUrlFromBasePathAndEncodedQuery() throws StockDataUnavailableException {
    // Inputs
    ApiClient client = client(answering(200, "{}"));
    Map<String, String> query = new LinkedHashMap<>();
    query.put("symbol", "BRK.B");
    query.put("q", "apple inc");

    // Action
    client.get("stock/profile2", query);

    // Assertion
    assertEquals("https://api.example.com/v1/stock/profile2?symbol=BRK.B&q=apple%20inc",
        sent.get(0).url().toString());
    assertEquals("GET", sent.get(0).method());
  }

  @Test
  void get_sendsTheKeyInTheHeaderNotTheUrl() throws StockDataUnavailableException {
    // Inputs
    ApiClient client = client(answering(200, "{}"));

    // Action
    client.get("quote", Map.of("symbol", "AAPL"));

    // Assertion
    assertEquals(KEY, sent.get(0).header("X-Test-Token"));
    assertFalse(sent.get(0).url().toString().contains(KEY));
  }

  // ---- failures ----

  @Test
  void get_unauthorized_saysTheKeyWasRejected() {
    // Action
    StockDataUnavailableException e = failure(answering(401, "{\"error\":\"Invalid API key\"}"));

    // Assertion
    assertEquals("Test /quote failed: Test rejected the API key (HTTP 401)", e.getMessage());
  }

  @Test
  void get_forbidden_saysTheKeyMayNotCoverIt() {
    // Action / Assertion
    assertTrue(failure(answering(403, "")).getMessage().contains("HTTP 403"));
  }

  @Test
  void get_tooManyRequests_saysItIsOutOfRequests() {
    // Action / Assertion
    assertEquals("Test /quote failed: Test is out of requests for now (HTTP 429)",
        failure(answering(429, "")).getMessage());
  }

  @Test
  void get_serverError_givesTheStatus() {
    // Action / Assertion
    assertEquals("Test /quote failed: Test answered HTTP 502",
        failure(answering(502, "<html>Bad gateway</html>")).getMessage());
  }

  @Test
  void get_notOk_keepsTheStatusAndBodyButLeavesTheBodyOutOfTheMessage() {
    // Action
    HttpStatusException e = assertInstanceOf(HttpStatusException.class,
        failure(answering(400, "{\"status\":\"error\"}")));

    // Assertion
    assertEquals(400, e.code());
    assertEquals("{\"status\":\"error\"}", e.body());
    assertFalse(e.getMessage().contains("status"));
  }

  @Test
  void get_networkFailure_wrapsTheIoException() {
    // Inputs
    Interceptor timeout = chain -> {
      throw new SocketTimeoutException("timeout");
    };

    // Action
    StockDataUnavailableException e = failure(timeout);

    // Assertion
    assertEquals("Test /quote failed: could not reach Test (timeout)", e.getMessage());
    assertInstanceOf(IOException.class, e.getCause());
  }

  @Test
  void get_anyFailure_neverShowsTheKey() {
    // Action / Assertion
    for (int code : new int[] {401, 403, 429, 500}) {
      assertFalse(failure(answering(code, KEY)).getMessage().contains(KEY));
    }
  }

  // ---- construction ----

  @Test
  void constructor_notAnHttpAddress_throws() {
    // Action / Assertion
    assertThrows(IllegalArgumentException.class,
        () -> new ApiClient(new OkHttpClient(), "Test", "ftp://example.com", "X-Test-Token", KEY));
  }

  @Test
  void defaultHttpClient_hasTimeouts() {
    // Action
    OkHttpClient http = ApiClient.defaultHttpClient();

    // Assertion
    assertEquals(5_000, http.connectTimeoutMillis());
    assertEquals(15_000, http.readTimeoutMillis());
    assertEquals(30_000, http.callTimeoutMillis());
  }

  // ---- helpers ----

  /** Returns a client whose requests the interceptor answers. */
  private ApiClient client(Interceptor answer) {
    OkHttpClient http = new OkHttpClient.Builder()
        .addInterceptor(chain -> {
          sent.add(chain.request());
          return answer.intercept(chain);
        })
        .build();
    return new ApiClient(http, "Test", "https://api.example.com/v1", "X-Test-Token", KEY);
  }

  /** Sends a quote request that must fail, and returns the exception. */
  private StockDataUnavailableException failure(Interceptor answer) {
    return assertThrows(StockDataUnavailableException.class,
        () -> client(answer).get("quote", Map.of("symbol", "AAPL")));
  }

  /** Answers every request with this status and body. */
  private static Interceptor answering(int code, String body) {
    return chain -> new Response.Builder()
        .request(chain.request())
        .protocol(Protocol.HTTP_1_1)
        .code(code)
        .message("")
        .body(ResponseBody.create(body, MediaType.get("application/json")))
        .build();
  }
}
