package use_case.port;

import entity.JobPosting;
import java.util.List;

/** Receives one completed board at a time on the calling search thread. */
@FunctionalInterface
public interface BoardProgress {
  /** Reports the new jobs (possibly empty) and how many boards have finished. */
  void onBoard(List<JobPosting> jobs, int completed, int total);
}
