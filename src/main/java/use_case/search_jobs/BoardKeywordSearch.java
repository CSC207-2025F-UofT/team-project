package use_case.search_jobs;

import entity.JobPosting;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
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
    JobFetchResult fetched = fetch(input.getBoard());
    Stream<JobPosting> matches = fetched.getJobs().stream();
    String location = input.getLocation().toLowerCase(Locale.ROOT);
    if (!location.isEmpty()) {
      matches =
          matches.filter(job -> job.getLocation().toLowerCase(Locale.ROOT).contains(location));
    }
    String query = input.getQuery().toLowerCase(Locale.ROOT);
    if (!query.isEmpty()) {
      List<Predicate<String>> terms =
          Arrays.stream(query.split("(?U)\\s+"))
              .map(BoardKeywordSearch::keyword)
              .collect(Collectors.toList());
      matches =
          matches.filter(
              job -> {
                String title = job.getTitle().toLowerCase(Locale.ROOT);
                String description = job.getDescriptionText().toLowerCase(Locale.ROOT);
                return terms.stream().allMatch(term -> term.test(title) || term.test(description));
              });
    }
    return new JobFetchResult(
        matches.collect(Collectors.toList()),
        fetched.getSuccessfulSources(),
        fetched.getFailures());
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

  private JobFetchResult fetch(String board) throws JobSourceException {
    if (board != null) {
      if (boards instanceof CompanyBoardSource) {
        return ((CompanyBoardSource) boards).fetchCompany(board);
      }
      throw new JobSourceException("This source does not support company selection.");
    }
    try {
      return boards.fetch();
    } catch (JobSourceException exception) {
      throw new JobSourceException("Search could not be completed. Please try again.");
    }
  }
}
