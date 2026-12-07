package use_case.search_jobs;

import entity.JobPosting;
import entity.WorkArrangement;

/** A manual Finder criterion. Any includes postings whose arrangement is unspecified. */
public enum WorkArrangementFilter {
  ANY(null),
  REMOTE(WorkArrangement.REMOTE),
  HYBRID(WorkArrangement.HYBRID),
  ONSITE(WorkArrangement.ONSITE);

  private final WorkArrangement mode;

  WorkArrangementFilter(WorkArrangement mode) {
    this.mode = mode;
  }

  boolean matches(JobPosting job) {
    return this == ANY || job.getWorkArrangements().contains(mode);
  }

  @Override
  public String toString() {
    return this == ANY ? "Any" : mode.getLabel();
  }
}
