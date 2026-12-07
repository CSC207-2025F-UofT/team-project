package interface_adapter.add_to_shortlist;

import entity.JobPosting;
import interface_adapter.recommendation.RecommendationPresenter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import use_case.recommendation.InternshipMatch;
import use_case.recommendation.RecommendationOutputBoundary;
import use_case.recommendation.RecommendationOutputData;

/** Keeps the shortlist lookup in sync with the recommendations currently on screen. */
public final class RecommendationPostingOutputDecorator
    implements RecommendationOutputBoundary {

  private final SearchResultPostingLookup lookup;
  private final RecommendationPresenter delegate;

  /**
   * Constructs the decorator.
   *
   * @param lookup storage for the original recommended postings
   * @param delegate the existing recommendation presenter
   */
  public RecommendationPostingOutputDecorator(
      SearchResultPostingLookup lookup,
      RecommendationPresenter delegate) {
    this.lookup = Objects.requireNonNull(lookup);
    this.delegate = Objects.requireNonNull(delegate);
  }

  @Override
  public void presentResults(RecommendationOutputData data) {
    List<JobPosting> postings = new ArrayList<>();

    for (InternshipMatch match : data.getMatches()) {
      postings.add(match.getPosting());
    }

    delegate.presentResults(data, () -> lookup.replaceResults(postings));
  }

  @Override
  public void presentRefresh(int checked, int total, boolean failed) {
    delegate.presentRefresh(checked, total, failed);
  }

  @Override
  public void presentError(String message) {
    delegate.presentError(message, () -> lookup.replaceResults(List.of()));
  }
}
