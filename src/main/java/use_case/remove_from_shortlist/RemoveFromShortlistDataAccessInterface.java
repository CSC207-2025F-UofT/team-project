package use_case.remove_from_shortlist;

import entity.JobPosting;
import java.util.Optional;

/** Data access operations required by the Remove from Shortlist use case. */
public interface RemoveFromShortlistDataAccessInterface {

  /**
   * Removes a posting from the user's shortlist if present.
   * The removal must be persisted before returning successfully.
   *
   * @param userId the identifier of the user
   * @param postingId the stable identifier of the posting
   * @return the removed posting, or empty if it was not saved
   * @throws IllegalStateException if persistence fails
   */
  Optional<JobPosting> removeIfPresent(String userId, String postingId);
}
