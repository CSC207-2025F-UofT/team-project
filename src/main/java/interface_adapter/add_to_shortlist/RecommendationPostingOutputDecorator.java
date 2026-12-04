package interface_adapter.add_to_shortlist;

import entity.JobPosting;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import use_case.recommendation.InternshipMatch;
import use_case.recommendation.RecommendationOutputBoundary;
import use_case.recommendation.RecommendationOutputData;

/** Remembers recommended postings before forwarding results to the presenter. */
public final class RecommendationPostingOutputDecorator
    implements RecommendationOutputBoundary {

  private final SearchResultPostingLookup lookup;
  private final RecommendationOutputBoundary delegate;

  /**
   * Constructs the decorator.
   *
   * @param lookup storage for the original recommended postings
   * @param delegate the existing recommendation presenter
   */
  public RecommendationPostingOutputDecorator(
      SearchResultPostingLookup lookup,
      RecommendationOutputBoundary delegate) {
    this.lookup = Objects.requireNonNull(lookup);
    this.delegate = Objects.requireNonNull(delegate);
  }

  @Override
  public void presentResults(RecommendationOutputData data) {
    List<JobPosting> postings = new ArrayList<>();

    for (InternshipMatch match : data.getMatches()) {
      postings.add(match.getPosting());
    }

    lookup.replaceResults(postings);
    delegate.presentResults(data);
  }

  @Override
  public void presentRefresh(int checked, int total, boolean failed) {
    delegate.presentRefresh(checked, total, failed);
  }

  @Override
  public void presentError(String message) {
    lookup.replaceResults(List.of());
    delegate.presentError(message);
  }
}
