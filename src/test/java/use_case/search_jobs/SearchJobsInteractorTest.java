package use_case.search_jobs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import entity.JobPosting;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import use_case.common.InternshipClassifier;
import use_case.port.BoardProgress;
import use_case.port.JobFetchResult;
import use_case.port.JobSource;
import use_case.port.JobSourceException;
import use_case.port.PagedJobSearchSource;
import use_case.port.SourceFailure;

class SearchJobsInteractorTest {
  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {" ", "\t\n", "\u2003", "\u00a0"})
  void blankInputFailsBeforeRetrieval(String query) {
    AtomicInteger fetches = new AtomicInteger();
    RecordingOutput output = new RecordingOutput();
    JobSource source =
        () -> {
          fetches.incrementAndGet();
          return new JobFetchResult(List.of(), List.of("a"), List.of());
        };
    new SearchJobsInteractor(source, output)
        .execute(new SearchJobsInputData(query, "\t", "\u00a0"));
    assertEquals(0, fetches.get());
    assertEquals("Enter keywords, a company, a location, or a work arrangement.", output.error);
    assertNull(output.success);
  }

  @Test
  void matchesEveryTermAcrossTitleAndDescriptionWithoutChangingSourceOrder() {
    JobPosting match = job("1", "SOFTWARE Intern", "Build services using Java.");
    List<JobPosting> jobs =
        new ArrayList<>(
            List.of(
                job("2", "Software Intern", "Python only"),
                match,
                job("3", "Internal Software Engineer", "Java"),
                job("4", "Java Co-op", "Develop software")));
    RecordingOutput output =
        run("  softWARE\tjava  ", new JobFetchResult(jobs, List.of("a"), List.of()));
    assertNull(output.error);
    assertEquals(List.of(match, jobs.get(3)), output.success.getJobs());
    assertEquals("2", jobs.get(0).getExternalJobId());
    assertThrows(UnsupportedOperationException.class, () -> output.success.getJobs().clear());
  }

  @Test
  void aiMatchesTechnicalTermsAndSkipsIncidentalLetters() {
    JobPosting rocket = job("1", "Launch Operations Intern", "Maintenance and paid time off.");
    JobPosting product = job("2", "Product Manager Intern", "We value AI-native curiosity.");
    JobPosting research = job("3", "Artificial Intelligence Intern", "Research.");
    JobPosting applied = job("4", "GenAI/ML Intern", "Build models.");
    JobFetchResult jobs =
        new JobFetchResult(List.of(rocket, product, research, applied), List.of("a"), List.of());
    assertEquals(List.of(product, research, applied), run("aI", jobs).success.getJobs());
    assertEquals(List.of(applied), run("AI ML", jobs).success.getJobs());
    assertTrue(run("TI", jobs).success.getJobs().isEmpty());
  }

  @Test
  void caseNormalizationDoesNotDependOnSystemLocale() {
    Locale previous = Locale.getDefault();
    try {
      Locale.setDefault(Locale.forLanguageTag("tr-TR"));
      RecordingOutput output =
          run(
              "INTERN",
              new JobFetchResult(List.of(job("1", "Intern", "")), List.of("a"), List.of()));
      assertEquals(1, output.success.getJobs().size());
    } finally {
      Locale.setDefault(previous);
    }
  }

  @Test
  void successfulEmptyBoardIsNotRetrievalFailure() {
    RecordingOutput output = run("java", new JobFetchResult(List.of(), List.of("a"), List.of()));
    assertNotNull(output.success);
    assertTrue(output.success.getJobs().isEmpty());
    assertNull(output.error);
  }

  @Test
  void partialFailureRemainsVisibleWhenNoPostingsMatch() {
    SourceFailure failure = new SourceFailure("offline", SourceFailure.Reason.TIMEOUT);
    RecordingOutput output =
        run(
            "java",
            new JobFetchResult(
                List.of(job("1", "Finance Intern", "Accounting")), List.of("a"), List.of(failure)));
    assertTrue(output.success.getJobs().isEmpty());
    assertEquals(List.of(failure), output.success.getFailures());
    assertNull(output.error);
  }

  @Test
  void completeFailureProducesOnlyAnError() {
    RecordingOutput output = new RecordingOutput();
    new SearchJobsInteractor(
            () -> {
              throw new JobSourceException("All boards failed");
            },
            output)
        .execute(new SearchJobsInputData("java"));
    assertNull(output.success);
    assertTrue(output.error.contains("could not be completed"));
  }

  @Test
  void keywordSearchFiltersBoardsWithoutProgressUpdates() throws JobSourceException {
    JobPosting match = job("1", "Software Intern", "");
    BoardKeywordSearch search = new BoardKeywordSearch(streamingBoards(match));
    assertEquals(List.of(match), search.search("software", "").getJobs());
    assertTrue(search.search("finance", "").getJobs().isEmpty());
  }

  @Test
  void companySelectionFailsForDirectoryOnlySources() {
    JobSource source = () -> fail("A selected company must not trigger a directory search");
    RecordingOutput output = new RecordingOutput();
    new SearchJobsInteractor(source, output).execute(new SearchJobsInputData("", "", "acme"));
    assertEquals("This source does not support company selection.", output.error);
    assertNull(output.success);
  }

  @Test
  void publishesTheFirstMatchWhileTheLastBoardIsStillPending() {
    JobPosting match = job("1", "Software Intern", "");
    List<List<JobPosting>> previews = new ArrayList<>();
    List<Integer> completedBoards = new ArrayList<>();
    RecordingOutput output =
        new RecordingOutput() {
          @Override
          public void prepareProgressView(List<JobPosting> matches, int completed, int total) {
            assertEquals(3, total);
            completedBoards.add(completed);
            previews.add(matches);
          }
        };
    new SearchJobsInteractor(streamingBoards(match), output)
        .execute(new SearchJobsInputData("software"));
    assertEquals(List.of(1, 2), completedBoards);
    assertEquals(List.of(List.of(), List.of(match)), previews);
    assertEquals(List.of(match), output.success.getJobs());
  }

  @Test
  void finalResultOnlyOutputPreservesPartialResultsAndWarnings() {
    JobPosting match = job("1", "Software Intern", "");
    RecordingOutput output = new RecordingOutput();
    output.prepareProgressView(List.of(match), 1, 2);
    assertNull(output.success);
    assertNull(output.error);
    SourceFailure timeout = new SourceFailure("b", SourceFailure.Reason.TIMEOUT);
    output.prepareSuccessView(
        new SearchJobsOutputData(List.of(match), List.of(timeout), "Search interrupted"));
    assertEquals(List.of(match), output.success.getJobs());
    assertEquals(List.of(timeout), output.success.getFailures());
    assertEquals("Search interrupted", output.success.getIncompleteReason());
    assertFalse(output.success.hasMore());
  }

  @Test
  void loadMoreBeforeSearchingReportsAnErrorWithoutFetching() {
    PagedJobSearchSource source = (input, page) -> fail("No search is active");
    RecordingOutput output = new RecordingOutput();
    new SearchJobsInteractor(source, output).execute(SearchJobsInputData.more());
    assertEquals("Start a search before loading more internships.", output.error);
    assertNull(output.success);
  }

  @Test
  void firstPageFailureIsReportedWithoutPublishingAnEmptyResult() {
    PagedJobSearchSource source =
        (input, page) -> {
          assertEquals(1, page);
          throw new JobSourceException("Provider unavailable");
        };
    RecordingOutput output = new RecordingOutput();
    new SearchJobsInteractor(source, output).execute(new SearchJobsInputData("software"));
    assertEquals("Provider unavailable", output.error);
    assertNull(output.success);
  }

  @Test
  void loadMoreRetriesTheFailedPageAndPreservesTheEarlierMatch() {
    JobPosting first = job("1", "Software Intern", "");
    JobPosting second = job("2", "Software Co-op", "");
    List<Integer> pages = new ArrayList<>();
    PagedJobSearchSource source =
        (input, page) -> {
          pages.add(page);
          if (pages.size() == 2) {
            throw new JobSourceException("Try again later");
          }
          return pageWith(page == 1 ? first : second, 2);
        };
    RecordingOutput output = new RecordingOutput();
    SearchJobsInteractor finder = new SearchJobsInteractor(source, output);
    finder.execute(new SearchJobsInputData("software"));
    assertEquals(List.of(first), output.success.getJobs());
    assertEquals("Try again later", output.success.getIncompleteReason());
    assertTrue(output.success.hasMore());
    finder.execute(SearchJobsInputData.more());
    assertEquals(List.of(1, 2, 2), pages);
    assertEquals(List.of(first, second), output.success.getJobs());
    assertTrue(output.success.getIncompleteReason().isEmpty());
    assertFalse(output.success.hasMore());
    assertNull(output.error);
  }

  @Test
  void repeatedPageWithNoTotalStopsAfterTwoRequests() {
    JobPosting first = job("1", "Software Intern", "");
    List<Integer> pages = new ArrayList<>();
    PagedJobSearchSource source =
        (input, page) -> {
          pages.add(page);
          assertTrue(pages.size() <= 2, "A duplicate page should end the search");
          return pageWith(first, -1);
        };
    RecordingOutput output = new RecordingOutput();
    new SearchJobsInteractor(source, output).execute(new SearchJobsInputData("software"));
    assertEquals(List.of(1, 2), pages);
    assertEquals(List.of(first), output.success.getJobs());
    assertEquals("The provider repeated earlier listings.", output.success.getIncompleteReason());
    assertFalse(output.success.hasMore());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "Software Intern", "SUMMER INTERNSHIP", "Engineering Co-op",
        "Engineering Co op", "Engineering Co‑op", "Interns - Finance"
      })
  void recognizesExplicitInternshipIndicators(String title) {
    assertTrue(InternshipClassifier.isInternship(title));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "Internal Tools Engineer",
        "International Sales",
        "Internet Engineer",
        "Cooper",
        "internee"
      })
  void doesNotTreatSubstringsAsInternshipIndicators(String title) {
    assertFalse(InternshipClassifier.isInternship(title));
  }

  private RecordingOutput run(String query, JobFetchResult result) {
    RecordingOutput output = new RecordingOutput();
    new SearchJobsInteractor(() -> result, output).execute(new SearchJobsInputData(query));
    return output;
  }

  private JobPosting job(String id, String title, String description) {
    return new JobPosting.Builder("greenhouse", "a", id)
        .title(title)
        .company("Company A")
        .descriptionText(description)
        .applicationUrl("https://example.com/jobs/" + id)
        .build();
  }

  private static JobSource streamingBoards(JobPosting match) {
    return new JobSource() {
      @Override
      public JobFetchResult fetch() {
        return new JobFetchResult(List.of(match), List.of("a", "b", "c"), List.of());
      }

      @Override
      public JobFetchResult fetch(BoardProgress progress) {
        progress.onBoard(List.of(), 1, 3);
        progress.onBoard(List.of(match), 2, 3);
        progress.onBoard(List.of(), 3, 3);
        return fetch();
      }
    };
  }

  private static PagedJobSearchSource.Page pageWith(JobPosting match, int total) {
    JobFetchResult result =
        new JobFetchResult(List.of(match), List.of(match.getBoardToken()), List.of());
    return new PagedJobSearchSource.Page(result, total);
  }

  private static class RecordingOutput implements SearchJobsOutputBoundary {
    private SearchJobsOutputData success;
    private String error;

    @Override
    public void prepareSuccessView(SearchJobsOutputData value) {
      success = value;
    }

    @Override
    public void prepareFailView(String message) {
      error = message;
    }
  }
}
