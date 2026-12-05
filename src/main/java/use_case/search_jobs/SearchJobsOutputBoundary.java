package use_case.search_jobs;

import entity.JobPosting;
import java.util.List;

/** Receives use-case outcomes without depending on a particular user interface. */
public interface SearchJobsOutputBoundary {
  /** Presents retrieved matches, including valid empty results and partial-source warnings. */
  void prepareSuccessView(SearchJobsOutputData output);

  /** Presents validation or retrieval failure; this must not appear as a successful zero count. */
  void prepareFailView(String message);

  /** Publishes a snapshot of matching rows while more boards are still being searched. */
  default void prepareProgressView(List<JobPosting> matches, int completed, int total) {}
}
