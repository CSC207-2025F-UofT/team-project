package use_case.search_jobs;

import entity.JobPosting;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import use_case.port.BoardProgress;
import use_case.port.CompanyBoardSource;
import use_case.port.JobFetchResult;
import use_case.port.JobSearchSource;
import use_case.port.JobSource;
import use_case.port.JobSourceException;

/** Implements Finder keyword matching over complete descriptions from company boards. */
final class BoardKeywordSearch implements JobSearchSource {
  private static final Pattern AI_TERM =
      Pattern.compile("(?U)\\b(?:ai|genai|artificial\\s+intelligence)\\b");
  private final JobSource boards;

  BoardKeywordSearch(JobSource boards) {
    this.boards = boards;
  }

  @Override
  public JobFetchResult search(String keywords, String location) throws JobSourceException {
    return search(new SearchJobsInputData(keywords, location));
  }

  @Override
  public JobFetchResult search(SearchJobsInputData input) throws JobSourceException {
    return search(input, (jobs, completed, total) -> {});
  }

  @Override
  public JobFetchResult search(SearchJobsInputData input, BoardProgress progress)
      throws JobSourceException {
    Predicate<JobPosting> matches = criteria(input);
    if (input.getBoard() != null) {
      if (!(boards instanceof CompanyBoardSource)) {
        throw new JobSourceException("This source does not support company selection.");
      }
      return filter(((CompanyBoardSource) boards).fetchCompany(input.getBoard()), matches);
    }
    // The final result can contain the same immutable postings in a different board order.
    Map<JobPosting, Boolean> checked = new IdentityHashMap<>();
    Predicate<JobPosting> cachedMatch = job -> checked.computeIfAbsent(job, matches::test);
    JobFetchResult result;
    try {
      result =
          boards.fetch(
              (jobs, completed, total) -> {
                List<JobPosting> batch =
                    jobs.stream().filter(cachedMatch).collect(Collectors.toList());
                progress.onBoard(batch, completed, total);
              });
    } catch (JobSourceException exception) {
      throw new JobSourceException("Search could not be completed. Please try again.");
    }
    return filter(result, cachedMatch);
  }

  private static JobFetchResult filter(JobFetchResult result, Predicate<JobPosting> matches) {
    return new JobFetchResult(
        result.getJobs().stream().filter(matches).collect(Collectors.toList()),
        result.getSuccessfulSources(),
        result.getFailures());
  }

  private static Predicate<JobPosting> criteria(SearchJobsInputData input) {
    String location = input.getLocation().toLowerCase(Locale.ROOT);
    String query = input.getQuery().toLowerCase(Locale.ROOT);
    List<Predicate<String>> terms =
        Arrays.stream(query.split("(?U)\\s+"))
            .filter(term -> !term.isEmpty())
            .map(BoardKeywordSearch::keyword)
            .collect(Collectors.toList());
    return job -> {
      if (!location.isEmpty() && !job.getLocation().toLowerCase(Locale.ROOT).contains(location)) {
        return false;
      }
      if (terms.isEmpty()) {
        return true;
      }
      String title = job.getTitle().toLowerCase(Locale.ROOT);
      String description = job.getDescriptionText().toLowerCase(Locale.ROOT);
      return terms.stream().allMatch(term -> term.test(title) || term.test(description));
    };
  }

  private static Predicate<String> keyword(String term) {
    if ("ai".equals(term)) {
      return AI_TERM.asPredicate();
    }
    if (term.matches("[\\p{L}\\p{N}]{1,2}")) {
      return Pattern.compile("(?U)\\b" + Pattern.quote(term) + "\\b").asPredicate();
    }
    return text -> text.contains(term);
  }
}
