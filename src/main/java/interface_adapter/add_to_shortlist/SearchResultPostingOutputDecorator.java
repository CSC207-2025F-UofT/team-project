package interface_adapter.add_to_shortlist;

import java.util.List;
import java.util.Objects;
import use_case.search_jobs.SearchJobsOutputBoundary;
import use_case.search_jobs.SearchJobsOutputData;

/** Remembers complete Finder postings before forwarding results to the usual presenter. */
public final class SearchResultPostingOutputDecorator implements SearchJobsOutputBoundary {
  private final SearchResultPostingLookup lookup;
  private final SearchJobsOutputBoundary delegate;

  /** Builds an output boundary that adds a posting lookup without changing Finder presentation. */
  public SearchResultPostingOutputDecorator(
      SearchResultPostingLookup lookup, SearchJobsOutputBoundary delegate) {
    this.lookup = Objects.requireNonNull(lookup);
    this.delegate = Objects.requireNonNull(delegate);
  }

  @Override
  public void prepareSuccessView(SearchJobsOutputData output) {
    lookup.replaceResults(output.getJobs());
    delegate.prepareSuccessView(output);
  }

  @Override
  public void prepareFailView(String message) {
    lookup.replaceResults(List.of());
    delegate.prepareFailView(message);
  }
}
