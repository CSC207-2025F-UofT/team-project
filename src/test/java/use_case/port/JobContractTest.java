package use_case.port;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;

import entity.JobPosting;
import entity.WorkArrangement;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.search_jobs.SearchJobsInputData;

class JobContractTest {
  @Test
  void basicSearchReceivesKeywordsAndLocationWithoutPublishingProgress() throws JobSourceException {
    JobFetchResult result = new JobFetchResult(List.of(), List.of("board"), List.of());
    JobSearchSource source =
        (keywords, location) -> {
          assertEquals("software", keywords);
          assertEquals("Toronto", location);
          return result;
        };
    assertSame(
        result,
        source.search(
            new SearchJobsInputData("software", "Toronto"),
            (jobs, completed, total) -> fail("A basic search reports only the final result")));
  }

  @Test
  void pagedSearchDefaultsToPageOneAndPreservesTheRequestedCriteria() throws JobSourceException {
    JobFetchResult result = new JobFetchResult(List.of(), List.of("jooble"), List.of());
    List<Integer> pages = new ArrayList<>();
    List<SearchJobsInputData> requests = new ArrayList<>();
    PagedJobSearchSource source =
        (input, page) -> {
          requests.add(input);
          pages.add(page);
          return new PagedJobSearchSource.Page(result, 0);
        };
    SearchJobsInputData criteria = SearchJobsInputData.withFilters("software", "Acme", "Toronto");
    assertSame(result, source.search(criteria));
    assertSame(result, source.search("software", "Toronto"));
    assertSame(result, source.fetchPage("software", "Toronto", 3).getResult());
    assertEquals(List.of(1, 1, 3), pages);
    assertSame(criteria, requests.get(0));
    for (SearchJobsInputData request : requests) {
      assertEquals("software", request.getQuery());
      assertEquals("Toronto", request.getLocation());
    }
  }

  @Test
  void snapshotIdentityIncludesBoardAndSurvivesTitleChanges() {
    JobPosting.Builder builder =
        new JobPosting.Builder("greenhouse", "a", "1")
            .title("Original Intern")
            .company("A")
            .applicationUrl("https://example.com/1");
    JobPosting old = builder.build();
    JobPosting updated = builder.title("Updated Intern").build();
    JobPosting anotherBoard =
        new JobPosting.Builder("greenhouse", "b", "1")
            .title("Original Intern")
            .company("B")
            .applicationUrl("https://example.com/1")
            .build();
    assertEquals(old.getStableId(), updated.getStableId());
    assertNotEquals(old.getStableId(), anotherBoard.getStableId());
    assertEquals("Original Intern", old.getTitle());
    assertEquals("", old.getLocation());
    assertEquals(WorkArrangement.UNKNOWN, old.getWorkArrangement());
  }

  @Test
  void defensiveCopiesPreventConsumersFromReorderingSharedCollections() {
    List<JobPosting> jobs = new ArrayList<>();
    List<String> sources = new ArrayList<>(List.of("a"));
    List<SourceFailure> failures =
        new ArrayList<>(List.of(new SourceFailure("b", SourceFailure.Reason.NETWORK)));
    JobFetchResult result = new JobFetchResult(jobs, sources, failures);
    sources.clear();
    failures.clear();
    assertEquals(1, result.getSuccessCount());
    assertEquals(List.of("b"), result.getFailedBoards());
    assertThrows(UnsupportedOperationException.class, () -> result.getJobs().clear());
    assertThrows(UnsupportedOperationException.class, () -> result.getFailures().clear());
    assertThrows(UnsupportedOperationException.class, () -> result.getFailedBoards().clear());
  }

  @Test
  void noSuccessfulSourceCannotBeRepresentedAsSuccess() {
    assertThrows(
        IllegalArgumentException.class, () -> new JobFetchResult(List.of(), List.of(), List.of()));
  }
}
