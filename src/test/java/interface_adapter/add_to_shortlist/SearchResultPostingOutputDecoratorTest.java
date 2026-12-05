package interface_adapter.add_to_shortlist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.JobPosting;
import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.search_jobs.SearchJobsOutputBoundary;
import use_case.search_jobs.SearchJobsOutputData;

class SearchResultPostingOutputDecoratorTest {
  @Test
  void forwardsResultsAndRetainsOriginalPostings() {
    SearchResultPostingLookup lookup = new SearchResultPostingLookup();
    RecordingBoundary presenter = new RecordingBoundary();
    SearchResultPostingOutputDecorator decorator =
        new SearchResultPostingOutputDecorator(lookup, presenter);
    JobPosting posting = posting("101");
    SearchJobsOutputData output = new SearchJobsOutputData(List.of(posting), List.of());

    decorator.prepareSuccessView(output);

    assertSame(output, presenter.received);
    assertSame(posting, lookup.findById(posting.getStableId()).orElseThrow());
  }

  @Test
  void newResultsReplaceOldResultsIncludingEmptySearches() {
    SearchResultPostingLookup lookup = new SearchResultPostingLookup();
    SearchResultPostingOutputDecorator decorator =
        new SearchResultPostingOutputDecorator(lookup, new RecordingBoundary());
    JobPosting first = posting("101");
    JobPosting second = posting("102");

    decorator.prepareSuccessView(new SearchJobsOutputData(List.of(first), List.of()));
    decorator.prepareSuccessView(new SearchJobsOutputData(List.of(second), List.of()));

    assertTrue(lookup.findById(first.getStableId()).isEmpty());
    assertSame(second, lookup.findById(second.getStableId()).orElseThrow());

    decorator.prepareSuccessView(new SearchJobsOutputData(List.of(), List.of()));
    assertTrue(lookup.findById(second.getStableId()).isEmpty());
  }

  @Test
  void failureClearsLookupAndForwardsMessage() {
    SearchResultPostingLookup lookup = new SearchResultPostingLookup();
    RecordingBoundary presenter = new RecordingBoundary();
    SearchResultPostingOutputDecorator decorator =
        new SearchResultPostingOutputDecorator(lookup, presenter);
    JobPosting posting = posting("101");
    decorator.prepareSuccessView(new SearchJobsOutputData(List.of(posting), List.of()));

    decorator.prepareFailView("Could not search.");

    assertEquals("Could not search.", presenter.error);
    assertTrue(lookup.findById(posting.getStableId()).isEmpty());
  }

  private static JobPosting posting(String id) {
    return new JobPosting.Builder("greenhouse", "example", id)
        .title("Software Intern")
        .company("Example")
        .applicationUrl("https://example.com/" + id)
        .build();
  }

  private static final class RecordingBoundary implements SearchJobsOutputBoundary {
    private SearchJobsOutputData received;
    private String error;

    @Override
    public void prepareSuccessView(SearchJobsOutputData output) {
      received = output;
    }

    @Override
    public void prepareFailView(String message) {
      error = message;
    }
  }
}