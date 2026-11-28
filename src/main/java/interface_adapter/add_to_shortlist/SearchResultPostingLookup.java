package interface_adapter.add_to_shortlist;

import entity.JobPosting;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Retains complete job postings from the latest Finder results.
 */
public final class SearchResultPostingLookup {

  private volatile Map<String, JobPosting> postingsById = Map.of();

  /**
   * Replaces the previous search results with the latest postings.
   *
   * @param postings the latest matching job postings
   */
  public void replaceResults(List<JobPosting> postings) {
    Objects.requireNonNull(postings);

    Map<String, JobPosting> updated = new HashMap<>();

    for (JobPosting posting : postings) {
      Objects.requireNonNull(posting);
      updated.putIfAbsent(posting.getStableId(), posting);
    }

    postingsById = Map.copyOf(updated);
  }

  /**
   * Finds the original job posting using its stable identifier.
   *
   * @param stableId the posting's stable identifier
   * @return the matching posting, if present
   */
  public Optional<JobPosting> findById(String stableId) {
    if (stableId == null) {
      return Optional.empty();
    }

    return Optional.ofNullable(postingsById.get(stableId));
  }
}
