package use_case.search_jobs;

import entity.JobPosting;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import use_case.common.InternshipClassifier;
import use_case.port.BoardProgress;
import use_case.port.JobFetchResult;
import use_case.port.JobSearchSource;
import use_case.port.JobSource;
import use_case.port.JobSourceException;
import use_case.port.PagedJobSearchSource;

/** UC4: validate a manual search and keep internships from the chosen search source. */
public final class SearchJobsInteractor implements SearchJobsInputBoundary {
  private static final long PROGRESS_INTERVAL_NANOS = TimeUnit.MILLISECONDS.toNanos(200);
  private PagedInternshipSearch activeSearch;
  private final JobSearchSource jobs;
  private final SearchJobsOutputBoundary output;

  /** Injects retrieval and output boundaries without depending on their concrete adapters. */
  public SearchJobsInteractor(JobSource jobs, SearchJobsOutputBoundary output) {
    this(new BoardKeywordSearch(jobs), output);
  }

  /** Uses a provider that can already search by keyword and location. */
  public SearchJobsInteractor(JobSearchSource jobs, SearchJobsOutputBoundary output) {
    this.jobs = jobs;
    this.output = output;
  }

  @Override
  public void execute(SearchJobsInputData input) {
    if (input.isLoadMore()) {
      if (activeSearch == null) {
        output.prepareFailView("Start a search before loading more internships.");
      } else {
        publishNextBatch();
      }
      return;
    }
    activeSearch = null;
    String query = normalize(input.getQuery());
    String location = normalize(input.getLocation());
    boolean paged = jobs instanceof PagedJobSearchSource;
    String company = normalize(paged ? input.getCompany() : input.getBoard());
    WorkArrangementFilter arrangement = input.getArrangement();
    if (query.isEmpty()
        && company.isEmpty()
        && location.isEmpty()
        && arrangement == WorkArrangementFilter.ANY) {
      output.prepareFailView("Enter keywords, a company, a location, or a work arrangement.");
      return;
    }
    if (paged) {
      SearchJobsInputData criteria =
          SearchJobsInputData.withFilters(query, company, location).withArrangement(arrangement);
      activeSearch = new PagedInternshipSearch((PagedJobSearchSource) jobs, criteria);
      publishNextBatch();
      return;
    }
    try {
      String board = company.isEmpty() ? null : company;
      JobFetchResult fetched =
          jobs.search(
              new SearchJobsInputData(query, location, board).withArrangement(arrangement),
              new SearchProgress(arrangement));
      List<JobPosting> matches = internships(fetched.getJobs(), arrangement);
      output.prepareSuccessView(new SearchJobsOutputData(matches, fetched.getFailures()));
    } catch (JobSourceException exception) {
      output.prepareFailView(exception.getMessage());
    }
  }

  private static List<JobPosting> internships(
      List<JobPosting> jobs, WorkArrangementFilter arrangement) {
    return jobs.stream()
        .filter(job -> InternshipClassifier.isInternship(job.getTitle()))
        .filter(arrangement::matches)
        .collect(Collectors.toList());
  }

  private final class SearchProgress implements BoardProgress {
    private final List<JobPosting> preview = new ArrayList<>();
    private final WorkArrangementFilter arrangement;
    private long lastUpdate;

    SearchProgress(WorkArrangementFilter arrangement) {
      this.arrangement = arrangement;
    }

    @Override
    public void onBoard(List<JobPosting> jobs, int completed, int total) {
      boolean previouslyEmpty = preview.isEmpty();
      preview.addAll(internships(jobs, arrangement));
      long now = System.nanoTime();
      if (completed < total
          && (completed == 1
              || (previouslyEmpty && !preview.isEmpty())
              || now - lastUpdate >= PROGRESS_INTERVAL_NANOS)) {
        output.prepareProgressView(List.copyOf(preview), completed, total);
        lastUpdate = now;
      }
    }
  }

  private void publishNextBatch() {
    try {
      output.prepareSuccessView(activeSearch.nextBatch());
    } catch (JobSourceException exception) {
      output.prepareFailView(exception.getMessage());
    }
  }

  private static String normalize(String text) {
    return text == null ? "" : text.replaceAll("(?U)\\s+", " ").trim();
  }
}
