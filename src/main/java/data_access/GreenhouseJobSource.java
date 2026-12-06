package data_access;

import entity.JobPosting;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.LongSupplier;
import org.json.JSONException;
import use_case.port.BoardProgress;
import use_case.port.CompanyBoardSource;
import use_case.port.JobFetchResult;
import use_case.port.JobSourceException;
import use_case.port.SourceFailure;

/** Retrieves and temporarily caches public boards shared by Finder and recommendations. */
public final class GreenhouseJobSource implements CompanyBoardSource {
  private static final int PARALLELISM = 4;
  private static final long FRESH_NANOS = Duration.ofMinutes(15).toNanos();
  private final HttpClient client;
  private final URI baseUri;
  private final List<JobBoard> boards;
  private final Duration timeout;
  private final LongSupplier nanoTime;
  private final GreenhouseJobMapper mapper = new GreenhouseJobMapper();
  private final Map<String, BoardResult> cache = new ConcurrentHashMap<>();
  private final ThreadPoolExecutor requests;

  /** Configures the board directory, HTTP transport and per-request timeout. */
  public GreenhouseJobSource(
      HttpClient client, URI baseUri, List<JobBoard> boards, Duration timeout) {
    this(client, baseUri, boards, timeout, System::nanoTime);
  }

  GreenhouseJobSource(
      HttpClient client,
      URI baseUri,
      List<JobBoard> boards,
      Duration timeout,
      LongSupplier nanoTime) {
    if (!baseUri.toString().endsWith("/") || timeout.isZero() || timeout.isNegative()) {
      throw new IllegalArgumentException("Use a trailing-slash boards URI and a positive timeout.");
    }
    this.client = client;
    this.baseUri = baseUri;
    this.boards = List.copyOf(boards);
    this.timeout = timeout;
    this.nanoTime = nanoTime;
    requests =
        new ThreadPoolExecutor(
            PARALLELISM,
            PARALLELISM,
            10,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(),
            task -> {
              Thread thread = new Thread(task, "greenhouse-board");
              thread.setDaemon(true);
              return thread;
            });
    requests.allowCoreThreadTimeOut(true);
  }

  @Override
  public Map<String, String> getCompanies() {
    Map<String, String> names = new LinkedHashMap<>();
    boards.forEach(board -> names.put(board.getToken(), board.getCompany()));
    return Collections.unmodifiableMap(names);
  }

  @Override
  public JobFetchResult fetchCompany(String selection) throws JobSourceException {
    final String token;
    try {
      token = JobBoard.tokenFrom(selection);
    } catch (IllegalArgumentException exception) {
      throw new JobSourceException("Enter a Greenhouse board token or a hosted board URL.");
    }
    String name = getCompanies().getOrDefault(token, token);
    return fetchBoards(List.of(new JobBoard(token, name)), (jobs, done, total) -> {}, false);
  }

  @Override
  public JobFetchResult fetch() throws JobSourceException {
    return fetch((jobs, done, total) -> {});
  }

  @Override
  public JobFetchResult fetch(BoardProgress progress) throws JobSourceException {
    return fetchBoards(boards, progress, false);
  }

  @Override
  public JobFetchResult refresh(BoardProgress progress) throws JobSourceException {
    return fetchBoards(boards, progress, true);
  }

  private JobFetchResult fetchBoards(
      List<JobBoard> selected, BoardProgress progress, boolean refresh)
      throws JobSourceException {
    long now = nanoTime.getAsLong();
    cache.entrySet().removeIf(entry -> now - entry.getValue().fetchedAt >= FRESH_NANOS);
    ExecutorCompletionService<BoardResult> finished = new ExecutorCompletionService<>(requests);
    List<Future<BoardResult>> submitted = new ArrayList<>();
    List<BoardResult> ordered = new ArrayList<>();
    try {
      for (int done = 0; done < selected.size(); done++) {
        while (submitted.size() < Math.min(selected.size(), done + PARALLELISM)) {
          JobBoard board = selected.get(submitted.size());
          submitted.add(finished.submit(() -> load(board, refresh)));
        }
        BoardResult result = finished.take().get();
        progress.onBoard(result.jobs, done + 1, selected.size());
      }
      for (Future<BoardResult> future : submitted) {
        ordered.add(future.get());
      }
    } catch (InterruptedException exception) {
      Thread.currentThread().interrupt();
      throw new JobSourceException("Job retrieval was interrupted.");
    } catch (ExecutionException exception) {
      throw new JobSourceException("Could not retrieve the requested job boards.");
    } finally {
      submitted.forEach(task -> task.cancel(true));
    }
    return combine(selected, ordered);
  }

  private static JobFetchResult combine(List<JobBoard> selected, List<BoardResult> ordered)
      throws JobSourceException {
    List<JobPosting> jobs = new ArrayList<>();
    List<String> successes = new ArrayList<>();
    List<SourceFailure> failures = new ArrayList<>();
    for (BoardResult result : ordered) {
      if (result.failure == null) {
        jobs.addAll(result.jobs);
        successes.add(result.token);
      } else {
        failures.add(result.failure);
      }
    }
    if (successes.isEmpty()) {
      if (selected.size() == 1) {
        throw new JobSourceException(
            "Could not retrieve the Greenhouse board "
                + selected.get(0).getCompany()
                + ". Please try again later.");
      }
      throw new JobSourceException("No configured job board could be retrieved.");
    }
    return new JobFetchResult(jobs, successes, failures);
  }

  private BoardResult load(JobBoard board, boolean refresh) {
    // A failed refresh must reach the caller while Finder keeps the original cache expiry.
    AtomicReference<BoardResult> response = new AtomicReference<>();
    cache.compute(
        board.getToken(),
        (key, cached) -> {
          if (!refresh && isFresh(cached)) {
            response.set(cached);
            return cached;
          }
          BoardResult downloaded = download(board);
          response.set(downloaded);
          if (downloaded.failure == null) {
            return downloaded;
          }
          return isFresh(cached) ? cached : null;
        });
    return response.get();
  }

  private boolean isFresh(BoardResult cached) {
    return cached != null && nanoTime.getAsLong() - cached.fetchedAt < FRESH_NANOS;
  }

  private BoardResult download(JobBoard board) {
    String token = board.getToken();
    HttpRequest request =
        HttpRequest.newBuilder(baseUri.resolve(token + "/jobs?content=true"))
            .timeout(timeout)
            .header("Accept", "application/json")
            .GET()
            .build();
    SourceFailure.Reason reason;
    try {
      HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() == 200) {
        return new BoardResult(
            token, List.copyOf(mapper.parse(response.body(), board)), null, nanoTime.getAsLong());
      }
      reason = SourceFailure.Reason.HTTP_ERROR;
    } catch (HttpTimeoutException exception) {
      reason = SourceFailure.Reason.TIMEOUT;
    } catch (IOException exception) {
      reason = SourceFailure.Reason.NETWORK;
    } catch (JSONException | IllegalArgumentException exception) {
      reason = SourceFailure.Reason.INVALID_RESPONSE;
    } catch (InterruptedException exception) {
      Thread.currentThread().interrupt();
      throw new CancellationException("Board retrieval was interrupted.");
    }
    return new BoardResult(
        token, List.of(), new SourceFailure(token, reason), nanoTime.getAsLong());
  }

  private static final class BoardResult {
    private final String token;
    private final List<JobPosting> jobs;
    private final SourceFailure failure;
    private final long fetchedAt;

    private BoardResult(
        String token, List<JobPosting> jobs, SourceFailure failure, long fetchedAt) {
      this.token = token;
      this.jobs = jobs;
      this.failure = failure;
      this.fetchedAt = fetchedAt;
    }
  }
}
