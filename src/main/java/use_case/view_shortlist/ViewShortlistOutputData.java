package use_case.view_shortlist;

import entity.JobPosting;
import java.util.List;
import java.util.Objects;

/** Output data containing retrieved shortlisted postings. */
public final class ViewShortlistOutputData {
  private final List<JobPosting> postings;

  /**
   * Constructs output data for a successfully retrieved shortlist.
   *
   * @param postings the user's saved internship postings
   */
  public ViewShortlistOutputData(List<JobPosting> postings) {
    this.postings = List.copyOf(Objects.requireNonNull(postings));
  }

  public List<JobPosting> getPostings() {
    return postings;
  }
}