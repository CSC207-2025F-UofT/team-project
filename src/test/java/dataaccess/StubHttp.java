package dataaccess;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * An HTTP client for tests that answers each path with a canned response instead of calling a
 * server, and remembers every request. A path with no answer gets HTTP 404.
 */
final class StubHttp {

  private record Answer(int code, String body) {}

  private final Map<String, Answer> answers = new HashMap<>();
  private final List<Request> requests = new ArrayList<>();
  private boolean offline;

  /** Answers requests whose path ends with {@code path} with this status and body. */
  StubHttp answer(String path, int code, String body) {
    answers.put(path, new Answer(code, body));
    return this;
  }

  /** Answers requests whose path ends with {@code path} with HTTP 200 and this body. */
  StubHttp answer(String path, String body) {
    return answer(path, 200, body);
  }

  /** Makes every request fail as if the network were down. */
  void goOffline() {
    offline = true;
  }

  /** Returns every request sent so far, oldest first. */
  List<Request> requests() {
    return List.copyOf(requests);
  }

  /** Returns how many requests went to a path ending with {@code path}. */
  long count(String path) {
    return requests.stream().filter(r -> r.url().encodedPath().endsWith(path)).count();
  }

  /** Builds an API client for {@code service} whose requests this stub answers. */
  ApiClient client(String service, String baseUrl) {
    return new ApiClient(http(), service, baseUrl, "X-Test-Token", "test-key");
  }

  /** Builds an HTTP client whose requests this stub answers. */
  OkHttpClient http() {
    return new OkHttpClient.Builder()
        .addInterceptor(chain -> {
          Request request = chain.request();
          requests.add(request);
          if (offline) {
            throw new IOException("network is down");
          }
          Answer answer = find(request.url().encodedPath());
          return new Response.Builder()
              .request(request)
              .protocol(Protocol.HTTP_1_1)
              .code(answer.code())
              .message("")
              .body(ResponseBody.create(answer.body(), MediaType.get("application/json")))
              .build();
        })
        .build();
  }

  private Answer find(String path) {
    for (Map.Entry<String, Answer> entry : answers.entrySet()) {
      if (path.endsWith("/" + entry.getKey())) {
        return entry.getValue();
      }
    }
    return new Answer(404, "");
  }
}
