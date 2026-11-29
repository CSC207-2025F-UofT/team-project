package interface_adapter.add_to_shortlist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.JobPosting;
import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.recommendation.InternshipMatch;
import use_case.recommendation.RecommendationOutputBoundary;
import use_case.recommendation.RecommendationOutputData;

/** Tests the decorator connecting Recommendations to UC8. */
class RecommendationPostingOutputDecoratorTest {

  @Test
  void forwardsResultsAndRetainsOriginalPostings() {
    SearchResultPostingLookup lookup = new SearchResultPostingLookup();
    RecordingBoundary presenter = new RecordingBoundary();

    RecommendationPostingOutputDecorator decorator =
        new RecommendationPostingOutputDecorator(lookup, presenter);

    JobPosting posting = posting("101");

    RecommendationOutputData output =
        new RecommendationOutputData(
            List.of(new InternshipMatch(posting, List.of("Python"))),
            List.of("Cloudflare"));

    decorator.presentResults(output);

    assertSame(output, presenter.received);
    assertSame(posting, lookup.findById(posting.getStableId()).orElseThrow());
    assertEquals(List.of("Cloudflare"), presenter.received.getFailedBoards());
  }

  @Test
  void newResultsReplaceOldResultsIncludingEmptyResults() {
    SearchResultPostingLookup lookup = new SearchResultPostingLookup();

    RecommendationPostingOutputDecorator decorator =
        new RecommendationPostingOutputDecorator(lookup, new RecordingBoundary());

    JobPosting first = posting("101");
    JobPosting second = posting("102");

    decorator.presentResults(
        new RecommendationOutputData(
            List.of(new InternshipMatch(first, List.of("Python"))),
            List.of()));

    decorator.presentResults(
        new RecommendationOutputData(
            List.of(new InternshipMatch(second, List.of("Java"))),
            List.of()));

    assertTrue(lookup.findById(first.getStableId()).isEmpty());
    assertSame(second, lookup.findById(second.getStableId()).orElseThrow());

    decorator.presentResults(new RecommendationOutputData(List.of(), List.of()));

    assertTrue(lookup.findById(second.getStableId()).isEmpty());
  }

  @Test
  void failureClearsLookupAndForwardsMessage() {
    SearchResultPostingLookup lookup = new SearchResultPostingLookup();
    RecordingBoundary presenter = new RecordingBoundary();

    RecommendationPostingOutputDecorator decorator =
        new RecommendationPostingOutputDecorator(lookup, presenter);

    JobPosting posting = posting("101");

    decorator.presentResults(
        new RecommendationOutputData(
            List.of(new InternshipMatch(posting, List.of("Python"))),
            List.of()));

    decorator.presentError("Could not load recommendations.");

    assertEquals("Could not load recommendations.", presenter.error);
    assertTrue(lookup.findById(posting.getStableId()).isEmpty());
  }

  private static JobPosting posting(String id) {
    return new JobPosting.Builder("greenhouse", "example", id)
        .title("Software Engineering Intern")
        .company("Example Company")
        .location("Toronto")
        .applicationUrl("https://example.com/" + id)
        .build();
  }

  private static final class RecordingBoundary implements RecommendationOutputBoundary {

    private RecommendationOutputData received;
    private String error;

    @Override
    public void presentResults(RecommendationOutputData data) {
      received = data;
    }

    @Override
    public void presentError(String message) {
      error = message;
    }
  }
}