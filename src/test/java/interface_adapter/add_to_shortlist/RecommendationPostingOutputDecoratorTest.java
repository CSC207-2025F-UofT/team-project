package interface_adapter.add_to_shortlist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.JobPosting;
import interface_adapter.recommendation.RecommendationPresenter;
import interface_adapter.recommendation.RecommendationViewModel;
import java.util.ArrayDeque;
import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.recommendation.InternshipMatch;
import use_case.recommendation.RecommendationOutputData;

/** Tests the decorator connecting Recommendations to UC8. */
class RecommendationPostingOutputDecoratorTest {

  @Test
  void forwardsResultsAndRetainsOriginalPostings() {
    SearchResultPostingLookup lookup = new SearchResultPostingLookup();
    RecommendationViewModel model = new RecommendationViewModel();

    RecommendationPostingOutputDecorator decorator =
        new RecommendationPostingOutputDecorator(
            lookup, new RecommendationPresenter(model, Runnable::run));

    JobPosting posting = posting("101");

    RecommendationOutputData output =
        new RecommendationOutputData(
            List.of(new InternshipMatch(posting, List.of("Python"))),
            List.of("Cloudflare"));

    decorator.presentResults(output);

    assertEquals(posting.getStableId(), model.getState().getRows().get(0).getStableId());
    assertSame(posting, lookup.findById(posting.getStableId()).orElseThrow());
    assertTrue(model.getState().getWarning().contains("Cloudflare"));
  }

  @Test
  void newResultsReplaceOldResultsIncludingEmptyResults() {
    SearchResultPostingLookup lookup = new SearchResultPostingLookup();

    RecommendationPostingOutputDecorator decorator =
        new RecommendationPostingOutputDecorator(
            lookup, new RecommendationPresenter(new RecommendationViewModel(), Runnable::run));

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
    RecommendationViewModel model = new RecommendationViewModel();

    RecommendationPostingOutputDecorator decorator =
        new RecommendationPostingOutputDecorator(
            lookup, new RecommendationPresenter(model, Runnable::run));

    JobPosting posting = posting("101");

    decorator.presentResults(
        new RecommendationOutputData(
            List.of(new InternshipMatch(posting, List.of("Python"))),
            List.of()));

    decorator.presentError("Could not load recommendations.");

    assertEquals("Could not load recommendations.", model.getState().getMessage());
    assertTrue(lookup.findById(posting.getStableId()).isEmpty());
  }

  @Test
  void keepsVisiblePostingsAvailableUntilQueuedResultsOrErrorsReachTheScreen() {
    ArrayDeque<Runnable> ui = new ArrayDeque<>();
    SearchResultPostingLookup lookup = new SearchResultPostingLookup();
    RecommendationViewModel model = new RecommendationViewModel();
    RecommendationPostingOutputDecorator decorator =
        new RecommendationPostingOutputDecorator(
            lookup, new RecommendationPresenter(model, ui::addLast));
    JobPosting first = posting("101");
    JobPosting second = posting("102");
    decorator.presentResults(
        new RecommendationOutputData(List.of(new InternshipMatch(first, List.of("Java"))),
            List.of()));
    ui.removeFirst().run();
    decorator.presentResults(
        new RecommendationOutputData(List.of(new InternshipMatch(second, List.of("Java"))),
            List.of()));

    String visible = model.getState().getRows().get(0).getStableId();
    assertSame(first, lookup.findById(visible).orElseThrow());
    ui.removeFirst().run();
    assertTrue(lookup.findById(first.getStableId()).isEmpty());
    decorator.presentError("Profile unavailable");
    visible = model.getState().getRows().get(0).getStableId();
    assertSame(second, lookup.findById(visible).orElseThrow());
    ui.removeFirst().run();
    assertTrue(model.getState().getRows().isEmpty());
    assertTrue(lookup.findById(visible).isEmpty());
  }

  @Test
  void forwardsRefreshProgressAndFailureWithoutClearingPostings() {
    SearchResultPostingLookup lookup = new SearchResultPostingLookup();
    RecommendationViewModel model = new RecommendationViewModel();
    RecommendationPostingOutputDecorator decorator =
        new RecommendationPostingOutputDecorator(
            lookup, new RecommendationPresenter(model, Runnable::run));
    JobPosting posting = posting("101");
    decorator.presentResults(
        new RecommendationOutputData(
            List.of(new InternshipMatch(posting, List.of("Python"))), List.of()));

    decorator.presentRefresh(2, 5, false);

    assertTrue(model.getState().isLoading());
    assertTrue(model.getState().getMessage().contains("2 of 5 company boards checked"));
    assertEquals(posting.getStableId(), model.getState().getRows().get(0).getStableId());
    assertSame(posting, lookup.findById(posting.getStableId()).orElseThrow());

    decorator.presentRefresh(2, 5, true);

    assertFalse(model.getState().isLoading());
    assertEquals("Showing previous results.", model.getState().getMessage());
    assertEquals(
        "Could not refresh job postings. Please try again.",
        model.getState().getWarning());
    assertEquals(posting.getStableId(), model.getState().getRows().get(0).getStableId());
    assertSame(posting, lookup.findById(posting.getStableId()).orElseThrow());
  }

  private static JobPosting posting(String id) {
    return new JobPosting.Builder("greenhouse", "example", id)
        .title("Software Engineering Intern")
        .company("Example Company")
        .location("Toronto")
        .applicationUrl("https://example.com/" + id)
        .build();
  }
}
