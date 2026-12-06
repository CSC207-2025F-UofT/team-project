package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import entity.JobPosting;
import entity.WorkArrangement;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import use_case.port.JobFetchResult;
import use_case.port.JobSourceException;
import use_case.port.SourceFailure;

class GreenhouseJobSourceTest {
  private HttpServer server;
  private ExecutorService serverExecutor;
  private URI base;
  private final AtomicReference<String> query = new AtomicReference<>();
  private final CountDownLatch releaseSlowResponse = new CountDownLatch(1);

  @BeforeEach
  void startServer() throws IOException {
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    serverExecutor = Executors.newCachedThreadPool();
    server.setExecutor(serverExecutor);
    server.start();
    base = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/boards/");
  }

  @AfterEach
  void stopServer() {
    releaseSlowResponse.countDown();
    server.stop(0);
    serverExecutor.shutdownNow();
  }

  @Test
  void mapsEncodedHtmlStableIdentityAndMissingFields() throws Exception {
    respond(
        "good",
        200,
        "{\"jobs\":[{\"id\":7,\"title\":\"Software Intern\","
            + "\"content\":\"&amp;lt;p&amp;gt;Java &amp;amp; SQL&amp;lt;/p&amp;gt;\","
            + "\"absolute_url\":\"https://example.com/jobs/7\"}]}");
    JobFetchResult result = source(Duration.ofSeconds(2), "good").fetch();
    JobPosting job = result.getJobs().get(0);
    assertEquals("content=true", query.get());
    assertEquals("greenhouse:good:7", job.getStableId());
    assertEquals("Java & SQL", job.getDescriptionText());
    assertEquals("", job.getLocation());
    assertEquals(WorkArrangement.UNKNOWN, job.getWorkArrangement());
    assertEquals(1, result.getSuccessCount());
  }

  @Test
  void separatesWorkingModeFromExplicitPostingGeography() throws Exception {
    JSONObject basePost =
        new JSONObject()
            .put("id", 1)
            .put("title", "Product Manager Intern")
            .put("absolute_url", "https://example.com/jobs/1");
    JSONArray offices = new JSONArray().put(new JSONObject().put("location", "London, UK"));
    basePost.put("offices", offices).put("location", new JSONObject().put("name", "In-Office"));
    JSONObject field =
        new JSONObject()
            .put("name", "Job Posting Location")
            .put("value", List.of("Lisbon, Portugal", "Porto, Portugal", "Lisbon, Portugal"));
    basePost.put("metadata", new JSONArray().put(field));
    JSONObject officeOnly = new JSONObject(basePost.toString());
    officeOnly.remove("metadata");
    JSONObject remote = new JSONObject(officeOnly.toString());
    remote.put("location", new JSONObject().put("name", "Remote"));
    JSONObject geographic = new JSONObject(basePost.toString());
    geographic.put("location", new JSONObject().put("name", "Augsburg, Germany"));
    JSONArray posts = new JSONArray().put(basePost).put(officeOnly).put(remote).put(geographic);
    respond("good", 200, new JSONObject().put("jobs", posts).toString());

    List<JobPosting> jobs = source(Duration.ofSeconds(2), "good").fetch().getJobs();
    assertEquals("Lisbon, Portugal / Porto, Portugal (In-Office)", jobs.get(0).getLocation());
    assertEquals(WorkArrangement.ONSITE, jobs.get(0).getWorkArrangement());
    assertEquals("London, UK (In-Office)", jobs.get(1).getLocation());
    assertEquals("Remote", jobs.get(2).getLocation());
    assertEquals(WorkArrangement.REMOTE, jobs.get(2).getWorkArrangement());
    assertEquals("Augsburg, Germany", jobs.get(3).getLocation());
  }

  @Test
  void inferredOnsiteArrangementUsesOfficeCity() throws Exception {
    JSONObject post =
          new JSONObject()
              .put("id", 42)
              .put("title", "Software Intern")
              .put("content", "This is an on-site role. Java required.")
              .put("offices",
                  new JSONArray().put(
                      new JSONObject().put("location", "Toronto")))
              .put("absolute_url", "https://example.com/jobs/42");

    respond(
          "good",
          200,
          new JSONObject()
              .put("jobs", new JSONArray().put(post))
              .toString());

    JobPosting job =
          source(Duration.ofSeconds(2), "good")
              .fetch()
              .getJobs()
              .get(0);

    assertEquals(WorkArrangement.ONSITE, job.getWorkArrangement());
    assertEquals("Toronto", job.getLocation());
  }

  @Test
  void partialHttpFailureKeepsSuccessfulEmptyBoard() throws Exception {
    respond("empty", 200, "{\"jobs\":[]}");
    respond("down", 503, "unavailable");
    JobFetchResult result = source(Duration.ofSeconds(2), "down", "empty").fetch();
    assertTrue(result.getJobs().isEmpty());
    assertEquals(List.of("empty"), result.getSuccessfulSources());
    assertEquals(List.of("down"), result.getFailedBoards());
    assertEquals(SourceFailure.Reason.HTTP_ERROR, result.getFailures().get(0).getReason());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "not json",
        "{}",
        "{\"jobs\":{}}",
        "{\"jobs\":[{\"title\":\"Intern\"}]}",
        "{\"jobs\":[{\"id\":7,\"title\":\"Intern\",\"absolute_url\":\"javascript:alert(1)\"}]}",
        "{\"jobs\":[{\"id\":7,\"title\":\"Intern\",\"absolute_url\":\"https://example.com\","
            + "\"location\":\"invalid\"}]}"
      })
  void malformedBoardIsReportedAsUnavailableRatherThanEmpty(String body) throws Exception {
    respond("bad", 200, body);
    respond("good", 200, "{\"jobs\":[]}");
    JobFetchResult result = source(Duration.ofSeconds(2), "bad", "good").fetch();
    assertEquals(List.of("bad"), result.getFailedBoards());
    assertEquals(SourceFailure.Reason.INVALID_RESPONSE, result.getFailures().get(0).getReason());
  }

  @Test
  void partialMalformedBoardNeverPublishesAnIncompleteUnlabelledList() throws Exception {
    respond(
        "bad",
        200,
        "{\"jobs\":[{\"id\":1,\"title\":\"Intern\","
            + "\"absolute_url\":\"https://example.com/1\"},{\"id\":2}]}");
    respond("good", 200, "{\"jobs\":[]}");
    JobFetchResult result = source(Duration.ofSeconds(2), "bad", "good").fetch();
    assertTrue(result.getJobs().isEmpty());
    assertEquals(List.of("bad"), result.getFailedBoards());
  }

  @Test
  void allBoardsFailAndNoBoardsConfiguredBothThrow() {
    respond("down", 429, "rate limited");
    assertThrows(JobSourceException.class, () -> source(Duration.ofSeconds(2), "down").fetch());
    assertThrows(JobSourceException.class, () -> source(Duration.ofSeconds(2)).fetch());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "startup",
        "https://job-boards.greenhouse.io/startup/",
        "https://boards.greenhouse.io/startup/jobs/42?gh_src=ref"
      })
  void searchesOnlyAnUnlistedBoardAndPreservesConfiguredBoards(String selection) throws Exception {
    respond(
        "startup",
        200,
        "{\"jobs\":[{\"id\":42,\"title\":\"Software Intern\","
            + "\"absolute_url\":\"https://example.com/jobs/42\"}]}");
    respond("configured", 200, "{\"jobs\":[]}");
    GreenhouseJobSource source = source(Duration.ofSeconds(2), "configured");
    JobFetchResult result = source.fetchCompany(selection);
    assertEquals(List.of("startup"), result.getSuccessfulSources());
    assertTrue(result.getFailedBoards().isEmpty());
    assertEquals("greenhouse:startup:42", result.getJobs().get(0).getStableId());
    assertEquals(List.of("configured"), source.fetch().getSuccessfulSources());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "",
        "two words",
        "../wrong",
        "https://example.org/startup",
        "https://job-boards.greenhouse.io/fake/path",
        "https://job-boards.greenhouse.io/"
      })
  void invalidCustomBoardReportsAnInputError(String selection) {
    JobSourceException failure =
        assertThrows(
            JobSourceException.class,
            () -> source(Duration.ofSeconds(2), "configured").fetchCompany(selection));
    assertTrue(failure.getMessage().contains("token or a hosted board URL"));
    org.junit.jupiter.api.Assertions.assertNull(query.get());
  }

  @Test
  void unavailableSelectedBoardReportsFailure() {
    respond("gone", 404, "{}");
    JobSourceException failure =
        assertThrows(
            JobSourceException.class,
            () -> source(Duration.ofSeconds(2), "a").fetchCompany("gone"));
    assertTrue(failure.getMessage().contains("gone"));
  }

  @Test
  void timeoutDoesNotPreventAnotherBoardFromSucceeding() throws Exception {
    server.createContext(
        "/boards/slow/jobs",
        exchange -> {
          try {
            releaseSlowResponse.await(3, TimeUnit.SECONDS);
          } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
          } finally {
            exchange.close();
          }
        });
    respond("good", 200, "{\"jobs\":[]}");
    JobFetchResult result = source(Duration.ofMillis(400), "slow", "good").fetch();
    assertEquals(List.of("good"), result.getSuccessfulSources());
    assertEquals(SourceFailure.Reason.TIMEOUT, result.getFailures().get(0).getReason());
  }

  @Test
  void interruptionPreservesInterruptFlagAndDoesNotPublishResults() {
    respond("good", 200, "{\"jobs\":[]}");
    GreenhouseJobSource source = source(Duration.ofSeconds(2), "good");
    Thread.currentThread().interrupt();
    try {
      assertThrows(JobSourceException.class, source::fetch);
      assertTrue(Thread.currentThread().isInterrupted());
    } finally {
      Thread.interrupted();
    }
  }

  @Test
  void failedRefreshPreservesFinderResultsUntilTheirOriginalExpiry() throws Exception {
    AtomicLong clock = new AtomicLong();
    GreenhouseJobSource source =
        new GreenhouseJobSource(
            HttpClient.newHttpClient(),
            base,
            List.of(new JobBoard("example", "Example")),
            Duration.ofSeconds(2),
            clock::get);
    respond(
        "example",
        200,
        "{\"jobs\":[{\"id\":7,\"title\":\"Software Intern\","
            + "\"absolute_url\":\"https://example.com/jobs/7\"}]}");
    final String id = source.fetchCompany("example").getJobs().get(0).getStableId();

    clock.set(Duration.ofMinutes(10).toNanos());
    server.removeContext("/boards/example/jobs");
    respond("example", 503, "Unavailable");
    assertThrows(JobSourceException.class, () -> source.refresh((jobs, done, total) -> {}));
    assertEquals(id, source.fetchCompany("example").getJobs().get(0).getStableId());

    clock.set(Duration.ofMinutes(15).toNanos());
    assertThrows(JobSourceException.class, () -> source.fetchCompany("example"));
  }

  @Test
  void directoryAndSelectedBoardReuseSuccessesAndRetryFailuresUntilExpiry() throws Exception {
    AtomicInteger good = new AtomicInteger();
    AtomicInteger flaky = new AtomicInteger();
    server.createContext(
        "/boards/",
        exchange -> {
          boolean isGood = exchange.getRequestURI().getPath().contains("/good/");
          int status = 200;
          if (isGood) {
            good.incrementAndGet();
          } else if (flaky.incrementAndGet() == 1) {
            status = 503;
          }
          byte[] body = "{\"jobs\":[]}".getBytes(StandardCharsets.UTF_8);
          exchange.sendResponseHeaders(status, body.length);
          try (java.io.OutputStream output = exchange.getResponseBody()) {
            output.write(body);
          }
        });
    AtomicLong clock = new AtomicLong();
    GreenhouseJobSource source =
        new GreenhouseJobSource(
            HttpClient.newHttpClient(),
            base,
            List.of(new JobBoard("good", "Good"), new JobBoard("flaky", "Flaky")),
            Duration.ofSeconds(2),
            clock::get);
    source.fetchCompany("good");
    assertEquals(List.of("flaky"), source.fetch().getFailedBoards());
    clock.addAndGet(Duration.ofMinutes(5).toNanos());
    assertEquals(2, source.fetch().getSuccessCount());
    source.fetchCompany("https://job-boards.greenhouse.io/good/");
    assertEquals(1, good.get());
    assertEquals(2, flaky.get());
    clock.addAndGet(Duration.ofMinutes(10).toNanos());
    source.fetch();
    assertEquals(2, good.get());
    assertEquals(2, flaky.get());
    source.refresh((jobs, done, total) -> {});
    source.fetch();
    assertEquals(3, good.get());
    assertEquals(3, flaky.get());
  }

  @Test
  void capsParallelRequestsAndReportsFastBoardsBeforeTheSlowFirstBoard() throws Exception {
    AtomicInteger active = new AtomicInteger();
    AtomicInteger peak = new AtomicInteger();
    CountDownLatch firstFour = new CountDownLatch(4);
    server.createContext(
        "/boards/",
        exchange -> {
          peak.accumulateAndGet(active.incrementAndGet(), Math::max);
          firstFour.countDown();
          try {
            if (!firstFour.await(5, TimeUnit.SECONDS)) {
              return;
            }
            if (exchange.getRequestURI().getPath().contains("/a/")) {
              releaseSlowResponse.await(5, TimeUnit.SECONDS);
            }
            byte[] body = "{\"jobs\":[]}".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
          } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
          } finally {
            active.decrementAndGet();
            exchange.close();
          }
        });
    List<String> tokens = List.of("a", "b", "c", "d", "e", "f");
    AtomicInteger completed = new AtomicInteger();
    JobFetchResult result =
        source(Duration.ofSeconds(8), tokens.toArray(new String[0]))
            .fetch(
                (jobs, checked, total) -> {
                  assertEquals(completed.incrementAndGet(), checked);
                  assertEquals(tokens.size(), total);
                  if (checked == 1) {
                    releaseSlowResponse.countDown();
                  }
                });
    assertEquals(4, peak.get());
    assertEquals(tokens.size(), completed.get());
    assertEquals(tokens, result.getSuccessfulSources());
  }

  private GreenhouseJobSource source(Duration timeout, String... tokens) {
    List<JobBoard> boards =
        java.util.Arrays.stream(tokens)
            .map(token -> new JobBoard(token, token + " company"))
            .collect(java.util.stream.Collectors.toList());
    return new GreenhouseJobSource(
        HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build(),
        base,
        boards,
        timeout);
  }

  private void respond(String token, int status, String body) {
    server.createContext(
        "/boards/" + token + "/jobs",
        exchange -> {
          query.set(exchange.getRequestURI().getRawQuery());
          byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
          exchange.sendResponseHeaders(status, bytes.length);
          try (java.io.OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
          } finally {
            exchange.close();
          }
        });
  }
}
